package com.example.domain

import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import kotlin.math.pow

data class PedigreeSummary(
    val bird: Bird,
    val father: Bird?,
    val mother: Bird?,
    val paternalGrandfather: Bird?,
    val paternalGrandmother: Bird?,
    val maternalGrandfather: Bird?,
    val maternalGrandmother: Bird?,
    val siblings: List<Bird>,
    val offspring: List<Bird>,
)

data class PedigreeTreeNode(
    val generation: Int,
    val roleLabel: String,
    val bird: Bird? = null,
    val customName: String = "",
    val fatherNode: PedigreeTreeNode? = null,
    val motherNode: PedigreeTreeNode? = null,
) {
    val displayTitle: String
        get() = bird?.displayTitle() ?: customName.ifBlank { "Unknown" }
    val hasKnownLineage: Boolean
        get() = bird != null || customName.isNotBlank()
}

data class InbreedingWarning(
    val riskLevel: String,
    val title: String,
    val detail: String,
)

data class InbreedingAnalysis(
    val coiPercent: Double,
    val riskTier: String,
    val relationshipSummary: String,
    val sharedAncestors: List<Bird>,
) {
    fun toWarningOrNull(male: Bird?, female: Bird?): InbreedingWarning? {
        if (riskTier == "Outcross") return null
        val pctLabel = "${"%.1f".format(coiPercent)}% COI"
        val detail = if (sharedAncestors.isNotEmpty()) {
            val names = sharedAncestors.take(3).joinToString(", ") { it.displayTitle() }
            "$relationshipSummary ($pctLabel). Shared ancestors: $names."
        } else {
            val pairLabel = if (male != null && female != null) {
                "between ${male.displayTitle()} and ${female.displayTitle()}"
            } else {
                "between selected birds"
            }
            "$relationshipSummary $pairLabel ($pctLabel)."
        }
        val legacyLevel = when (riskTier) {
            "Critical", "Severe" -> "Critical"
            "High" -> "High"
            else -> "Moderate"
        }
        return InbreedingWarning(
            riskLevel = legacyLevel,
            title = "$riskTier Risk · $relationshipSummary ($pctLabel)",
            detail = detail
        )
    }
}

data class MateCandidateScore(
    val candidate: Bird,
    val inbreeding: InbreedingAnalysis,
    val forecast: GeneticsCalculationResult?,
    val topOffspring: List<ChickOutcome>,
    val targetMatchPct: Double,
    val alreadyPairedElsewhere: Boolean,
    val readinessNote: String,
    val overallScore: Int,
    val focalGeneticsSummary: String = "",
    val candidateGeneticsSummary: String = "",
    val sameGeneticsMatchPct: Double = 0.0,
    val geneticsMatchReason: String = "",
)

object PedigreeAnalyzer {
    private const val MAX_ANCESTOR_DEPTH = 6

    fun buildSummary(bird: Bird, allBirds: List<Bird>): PedigreeSummary {
        val byId = allBirds.associateBy { it.id }
        val father = bird.fatherId.takeIf { it.isNotBlank() }?.let { byId[it] }
        val mother = bird.motherId.takeIf { it.isNotBlank() }?.let { byId[it] }

        val pGf = father?.fatherId?.takeIf { it.isNotBlank() }?.let { byId[it] }
        val pGm = father?.motherId?.takeIf { it.isNotBlank() }?.let { byId[it] }
        val mGf = mother?.fatherId?.takeIf { it.isNotBlank() }?.let { byId[it] }
        val mGm = mother?.motherId?.takeIf { it.isNotBlank() }?.let { byId[it] }

        val siblings = allBirds.filter { other ->
            other.id != bird.id && (
                (bird.fatherId.isNotBlank() && other.fatherId == bird.fatherId) ||
                    (bird.motherId.isNotBlank() && other.motherId == bird.motherId)
                )
        }
        val offspring = allBirds.filter { other ->
            other.fatherId == bird.id || other.motherId == bird.id
        }
        return PedigreeSummary(
            bird = bird,
            father = father,
            mother = mother,
            paternalGrandfather = pGf,
            paternalGrandmother = pGm,
            maternalGrandfather = mGf,
            maternalGrandmother = mGm,
            siblings = siblings,
            offspring = offspring
        )
    }

    /**
     * Builds a recursive 4-generation pedigree tree (Gen 0 = bird, Gen 1 = parents,
     * Gen 2 = grandparents, Gen 3 = great-grandparents) preserving custom parent names.
     */
    fun buildPedigreeTree(
        bird: Bird,
        allBirds: List<Bird>,
        maxGenerations: Int = 3,
    ): PedigreeTreeNode {
        val byId = allBirds.associateBy { it.id }
        fun buildNode(
            current: Bird?,
            customName: String,
            generation: Int,
            roleLabel: String,
            visited: Set<String>,
        ): PedigreeTreeNode {
            if (generation >= maxGenerations || current == null || current.id in visited) {
                return PedigreeTreeNode(
                    generation = generation,
                    roleLabel = roleLabel,
                    bird = current,
                    customName = customName
                )
            }
            val nextVisited = visited + current.id
            val father = current.fatherId.takeIf { it.isNotBlank() }?.let { byId[it] }
            val mother = current.motherId.takeIf { it.isNotBlank() }?.let { byId[it] }
            return PedigreeTreeNode(
                generation = generation,
                roleLabel = roleLabel,
                bird = current,
                customName = customName,
                fatherNode = buildNode(
                    current = father,
                    customName = current.fatherName,
                    generation = generation + 1,
                    roleLabel = "Sire",
                    visited = nextVisited
                ),
                motherNode = buildNode(
                    current = mother,
                    customName = current.motherName,
                    generation = generation + 1,
                    roleLabel = "Dam",
                    visited = nextVisited
                )
            )
        }
        return buildNode(bird, bird.displayTitle(), 0, "Subject", emptySet())
    }

    /**
     * Calculates Wright's Coefficient of Inbreeding (COI %) for a prospective offspring
     * of [male] x [female] across all recorded pedigree generations (up to depth 6).
     */
    fun analyzeInbreeding(male: Bird?, female: Bird?, allBirds: List<Bird>): InbreedingAnalysis {
        if (male == null || female == null) {
            return InbreedingAnalysis(0.0, "Outcross", "Select both parents to analyze lineage", emptyList())
        }
        if (male.id.isNotBlank() && male.id == female.id) {
            return InbreedingAnalysis(100.0, "Critical", "Same bird selected for both roles", listOf(male))
        }
        val byId = allBirds.associateBy { it.id }
        val coiCache = mutableMapOf<Pair<String, String>, Double>()

        fun individualCoi(birdId: String): Double {
            val b = byId[birdId] ?: return 0.0
            val fid = b.fatherId
            val mid = b.motherId
            if (fid.isBlank() || mid.isBlank() || fid == birdId || mid == birdId) return 0.0
            val key = if (fid <= mid) fid to mid else mid to fid
            return coiCache.getOrPut(key) {
                computePairKinshipFraction(fid, mid, byId, ::individualCoi)
            }
        }

        val coiFraction = computePairKinshipFraction(male.id, female.id, byId, ::individualCoi)
        val coiPct = (coiFraction * 100.0).coerceIn(0.0, 100.0)

        val maleAncestors = collectAncestorsMap(male.id, byId)
        val femaleAncestors = collectAncestorsMap(female.id, byId)
        val sharedIds = maleAncestors.keys.intersect(femaleAncestors.keys)
        val sharedBirds = sharedIds.mapNotNull { byId[it] }

        val shareFather = male.fatherId.isNotBlank() && male.fatherId == female.fatherId
        val shareMother = male.motherId.isNotBlank() && male.motherId == female.motherId
        val directParent = male.fatherId == female.id || male.motherId == female.id ||
            female.fatherId == male.id || female.motherId == male.id

        val relationship = when {
            directParent -> "Parent-Offspring Pairing"
            shareFather && shareMother -> "Full-Sibling Pairing"
            shareFather || shareMother -> "Half-Sibling Pairing"
            coiPct >= 12.0 -> "Close line-breeding overlap"
            coiPct >= 6.0 -> "Cousin / grandparent bloodline overlap"
            coiPct > 0.0 -> "Distant shared ancestor (${sharedBirds.size})"
            else -> "Clean outcross — no shared recorded ancestors"
        }

        val riskTier = when {
            coiPct >= 20.0 -> "Severe"
            coiPct >= 12.5 -> "High"
            coiPct >= 6.25 -> "Moderate"
            coiPct > 0.0 -> "Low"
            else -> "Outcross"
        }

        return InbreedingAnalysis(
            coiPercent = coiPct,
            riskTier = riskTier,
            relationshipSummary = relationship,
            sharedAncestors = sharedBirds
        )
    }

    private fun computePairKinshipFraction(
        sireId: String,
        damId: String,
        byId: Map<String, Bird>,
        individualCoi: (String) -> Double,
    ): Double {
        if (sireId.isBlank() || damId.isBlank()) return 0.0
        val sirePaths = collectAncestorPaths(sireId, byId)
        val damPaths = collectAncestorPaths(damId, byId)
        val commonAncestors = sirePaths.keys.intersect(damPaths.keys)
        if (commonAncestors.isEmpty()) return 0.0

        var sum = 0.0
        for (ancestorId in commonAncestors) {
            val pathsFromSire = sirePaths[ancestorId].orEmpty()
            val pathsFromDam = damPaths[ancestorId].orEmpty()
            val fa = individualCoi(ancestorId)
            for (p1 in pathsFromSire) {
                for (p2 in pathsFromDam) {
                    // Paths p1 and p2 must be vertex-disjoint except at the terminal common ancestor
                    val inner1 = if (p1.size > 1) p1.subList(0, p1.size - 1).toSet() else emptySet()
                    val inner2 = if (p2.size > 1) p2.subList(0, p2.size - 1).toSet() else emptySet()
                    if (inner1.intersect(inner2).isEmpty() && ancestorId !in inner1 && ancestorId !in inner2) {
                        val n1 = p1.size - 1
                        val n2 = p2.size - 1
                        sum += 0.5.pow(n1 + n2 + 1) * (1.0 + fa)
                    }
                }
            }
        }
        return sum.coerceIn(0.0, 1.0)
    }

    private fun collectAncestorPaths(
        startId: String,
        byId: Map<String, Bird>,
    ): Map<String, List<List<String>>> {
        val result = mutableMapOf<String, MutableList<List<String>>>()
        fun dfs(currentId: String, path: List<String>, depth: Int) {
            val nextPath = path + currentId
            result.getOrPut(currentId) { mutableListOf() }.add(nextPath)
            if (depth >= MAX_ANCESTOR_DEPTH) return
            val bird = byId[currentId] ?: return
            val fid = bird.fatherId.trim()
            val mid = bird.motherId.trim()
            if (fid.isNotBlank() && fid !in nextPath && byId.containsKey(fid)) {
                dfs(fid, nextPath, depth + 1)
            }
            if (mid.isNotBlank() && mid != fid && mid !in nextPath && byId.containsKey(mid)) {
                dfs(mid, nextPath, depth + 1)
            }
        }
        if (startId.isNotBlank()) {
            dfs(startId, emptyList(), 0)
        }
        return result
    }

    private fun collectAncestorsMap(
        startId: String,
        byId: Map<String, Bird>,
    ): Map<String, Int> {
        val dist = mutableMapOf<String, Int>()
        val queue = ArrayDeque<Pair<String, Int>>()
        queue.add(startId to 0)
        while (queue.isNotEmpty()) {
            val (id, d) = queue.removeFirst()
            if (id.isBlank() || (dist[id] != null && dist[id]!! <= d) || d > MAX_ANCESTOR_DEPTH) continue
            dist[id] = d
            val b = byId[id] ?: continue
            if (b.fatherId.isNotBlank() && byId.containsKey(b.fatherId)) queue.add(b.fatherId to d + 1)
            if (b.motherId.isNotBlank() && byId.containsKey(b.motherId)) queue.add(b.motherId to d + 1)
        }
        return dist
    }

    fun checkPairingRisk(male: Bird?, female: Bird?, allBirds: List<Bird>): InbreedingWarning? {
        if (male == null || female == null) return null
        if (male.id == female.id) {
            return InbreedingWarning("Critical", "Same Bird Selected", "Male and female cannot be the same bird.")
        }
        val coiAnalysis = analyzeInbreeding(male, female, allBirds)
        if (coiAnalysis.coiPercent > 0.0) {
            return coiAnalysis.toWarningOrNull(male, female)
        }
        // Fallback name-based check when custom parent names are recorded without linked IDs
        val fFatherName = female.fatherName.trim()
        val mFatherName = male.fatherName.trim()
        val fMotherName = female.motherName.trim()
        val mMotherName = male.motherName.trim()
        if ((fFatherName.isNotBlank() && fFatherName.equals(mFatherName, ignoreCase = true)) ||
            (fMotherName.isNotBlank() && fMotherName.equals(mMotherName, ignoreCase = true))
        ) {
            return InbreedingWarning(
                riskLevel = "Moderate",
                title = "Shared Custom Parent Name",
                detail = "Both birds share a recorded parent name. Double-check lineage before pairing."
            )
        }
        return null
    }

    private fun formatGeneticsSummary(g: ParentGenetics): String {
        val vis = g.visualGenes.joinToString(" + ").ifBlank { "Normal / Wild Type" }
        val spl = g.splitGenes.joinToString(", ")
        return if (spl.isNotBlank()) "$vis (split $spl)" else vis
    }

    private fun computeSameGeneticsMatchPct(
        focalGenetics: ParentGenetics,
        candidateGenetics: ParentGenetics,
        allOutcomes: List<ChickOutcome>,
    ): Double {
        val focalVisual = focalGenetics.visualGenes.map { it.trim().lowercase() }.filter { it.isNotBlank() }
        val focalSplit = focalGenetics.splitGenes.map { it.trim().lowercase() }.filter { it.isNotBlank() }
        if (focalVisual.isEmpty() && focalSplit.isEmpty()) return 0.0

        val totalTraitWeight = focalVisual.size + focalSplit.size * 0.65
        if (totalTraitWeight <= 0.0) return 0.0

        if (allOutcomes.isNotEmpty()) {
            val weighted = allOutcomes.sumOf { out ->
                val outVis = (out.visualTraits + out.compoundName).map { it.trim().lowercase() }
                val outSpl = out.splitTraits.map { it.trim().lowercase() }

                val visScore = focalVisual.sumOf { trait ->
                    val exactVis = outVis.any { it == trait || it.contains(trait) || trait.contains(it) }
                    val inSpl = outSpl.any { it == trait || it.contains(trait) || trait.contains(it) }
                    when {
                        exactVis -> 1.0
                        inSpl -> 0.35
                        else -> 0.0
                    }
                }
                val splScore = focalSplit.sumOf { trait ->
                    val exactVis = outVis.any { it == trait || it.contains(trait) || trait.contains(it) }
                    val inSpl = outSpl.any { it == trait || it.contains(trait) || trait.contains(it) }
                    when {
                        exactVis -> 0.65
                        inSpl -> 0.5
                        else -> 0.0
                    }
                }
                val fraction = ((visScore + splScore) / totalTraitWeight).coerceIn(0.0, 1.0)
                out.percentage * fraction
            }
            // maleOutcomes (~100%) + femaleOutcomes (~100%) -> divide by 2.0
            val offspringPct = (weighted / 2.0).coerceIn(0.0, 100.0)
            if (offspringPct > 0.0) return offspringPct
        }

        // Direct fallback comparison when custom genetics names are entered
        val candPool = (candidateGenetics.visualGenes + candidateGenetics.splitGenes)
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
        if (candPool.isEmpty()) return 0.0
        val shared = (focalVisual + focalSplit).count { fTrait ->
            candPool.any { cTrait -> cTrait == fTrait || cTrait.contains(fTrait) || fTrait.contains(cTrait) }
        }
        return ((shared.toDouble() / (focalVisual.size + focalSplit.size).coerceAtLeast(1)) * 100.0)
            .coerceIn(0.0, 100.0)
    }

    /**
     * Ranks opposite-sex compatible birds in the aviary for [focalBird], combining
     * Wright's COI %, breeding availability, active pair status, uploaded genetics match, and target trait match.
     */
    fun rankMatesForBird(
        focalBird: Bird,
        allBirds: List<Bird>,
        allPairs: List<BreedingPair>,
        targetTraitFilter: String = "",
    ): List<MateCandidateScore> {
        val activePairedIds = allPairs
            .filter { it.status !in listOf("Separated", "Retired") }
            .flatMap { listOf(it.maleBirdId, it.femaleBirdId) }
            .filter { it.isNotBlank() }
            .toSet()

        val desiredGender = when {
            focalBird.gender.equals("Male", ignoreCase = true) -> "Female"
            focalBird.gender.equals("Female", ignoreCase = true) -> "Male"
            else -> ""
        }
        val focalSpecies = focalBird.speciesName.trim()
        val candidates = allBirds.filter { candidate ->
            candidate.id != focalBird.id &&
                !candidate.archived &&
                candidate.availabilityStatus !in listOf("Sold", "Deceased") &&
                (focalSpecies.isBlank() || candidate.speciesName.equals(focalSpecies, ignoreCase = true)) &&
                (desiredGender.isBlank() || candidate.gender.equals(desiredGender, ignoreCase = true) || candidate.gender == "Unknown")
        }

        val focalIsMale = focalBird.gender.equals("Male", ignoreCase = true)
        val focalGenetics = AvianGeneticsEngine.extractGenetics(focalBird, isMale = focalIsMale)
        val hasFocalGenetics = focalGenetics.visualGenes.isNotEmpty() || focalGenetics.splitGenes.isNotEmpty()
        val focalGeneticsSummary = formatGeneticsSummary(focalGenetics)

        val cleanFilter = targetTraitFilter.trim()
        return candidates.map { candidate ->
            val male = if (focalBird.gender.equals("Female", ignoreCase = true) || candidate.gender.equals("Male", ignoreCase = true)) candidate else focalBird
            val female = if (male.id == candidate.id) focalBird else candidate
            val candIsMale = candidate.gender.equals("Male", ignoreCase = true) ||
                (!candidate.gender.equals("Female", ignoreCase = true) && !focalIsMale)
            val candidateGenetics = AvianGeneticsEngine.extractGenetics(candidate, isMale = candIsMale)
            val candidateGeneticsSummary = formatGeneticsSummary(candidateGenetics)

            val coi = analyzeInbreeding(male, female, allBirds)
            val spName = focalSpecies.ifBlank { candidate.speciesName }
            val forecast = runCatching {
                AvianGeneticsEngine.calculate(
                    speciesName = spName,
                    father = AvianGeneticsEngine.extractGenetics(male, isMale = true),
                    mother = AvianGeneticsEngine.extractGenetics(female, isMale = false)
                )
            }.getOrNull()
            val allOutcomes = forecast?.let { f ->
                (f.maleOutcomes + f.femaleOutcomes)
                    .sortedByDescending { it.percentage }
                    .distinctBy { "${it.gender}_${it.compoundName}_${it.splitTraits.joinToString()}" }
            }.orEmpty()

            val targetPct = if (cleanFilter.isBlank()) {
                0.0
            } else {
                val weighted = allOutcomes.sumOf { out ->
                    val isVisual = out.visualTraits.any { it.contains(cleanFilter, ignoreCase = true) } ||
                        out.compoundName.contains(cleanFilter, ignoreCase = true)
                    val isSplit = out.splitTraits.any { it.contains(cleanFilter, ignoreCase = true) }
                    when {
                        isVisual -> out.percentage
                        isSplit -> out.percentage * 0.5
                        else -> 0.0
                    }
                }
                (weighted / 2.0).coerceIn(0.0, 100.0) // average across 50% M / 50% F pools
            }

            val sameGeneticsPct = computeSameGeneticsMatchPct(
                focalGenetics = focalGenetics,
                candidateGenetics = candidateGenetics,
                allOutcomes = allOutcomes
            )
            val hasCandidateGenetics = candidateGenetics.visualGenes.isNotEmpty() || candidateGenetics.splitGenes.isNotEmpty()
            val reason = when {
                !hasFocalGenetics -> "Add genetics on ${focalBird.displayTitle()} to rank same-morph matches"
                sameGeneticsPct >= 50.0 -> "${sameGeneticsPct.toInt()}% chicks match your bird's genetics"
                sameGeneticsPct > 0.0 -> "${sameGeneticsPct.toInt()}% chance of reproducing ${focalGenetics.visualGenes.firstOrNull() ?: focalGenetics.splitGenes.firstOrNull() ?: "same"}"
                !hasCandidateGenetics -> "No genetics saved on candidate yet — produces Normal/split offspring"
                else -> "Different genetics ($candidateGeneticsSummary) · 0% direct morph match"
            }

            val isAlreadyPaired = candidate.id in activePairedIds
            val isHealthy = candidate.healthStatus == "Healthy"
            val isResting = candidate.availabilityStatus == "Resting"
            val score = buildMateCompatibilityScore(
                coiPercent = coi.coiPercent,
                isAlreadyPaired = isAlreadyPaired,
                isHealthy = isHealthy,
                isResting = isResting,
                exactGenderMatch = desiredGender.isBlank() || candidate.gender.equals(desiredGender, ignoreCase = true),
                targetMatchPct = targetPct,
                hasTargetFilter = cleanFilter.isNotBlank(),
                sameGeneticsMatchPct = sameGeneticsPct,
                hasFocalGenetics = hasFocalGenetics
            )
            val readiness = when {
                !isHealthy -> "${candidate.healthStatus} · Needs care"
                isAlreadyPaired -> "Currently Paired"
                isResting -> "Resting"
                candidate.gender == "Unknown" -> "Unsexed · Available"
                else -> "Ready · Available"
            }

            MateCandidateScore(
                candidate = candidate,
                inbreeding = coi,
                forecast = forecast,
                topOffspring = allOutcomes.take(4),
                targetMatchPct = targetPct,
                alreadyPairedElsewhere = isAlreadyPaired,
                readinessNote = readiness,
                overallScore = score,
                focalGeneticsSummary = focalGeneticsSummary,
                candidateGeneticsSummary = candidateGeneticsSummary,
                sameGeneticsMatchPct = sameGeneticsPct,
                geneticsMatchReason = reason
            )
        }.sortedWith(
            compareByDescending<MateCandidateScore> { it.overallScore }
                .thenByDescending { it.sameGeneticsMatchPct }
                .thenBy { it.inbreeding.coiPercent }
        )
    }

    private fun buildMateCompatibilityScore(
        coiPercent: Double,
        isAlreadyPaired: Boolean,
        isHealthy: Boolean,
        isResting: Boolean,
        exactGenderMatch: Boolean,
        targetMatchPct: Double,
        hasTargetFilter: Boolean,
        sameGeneticsMatchPct: Double = 0.0,
        hasFocalGenetics: Boolean = false,
    ): Int {
        var score = 100.0
        // Heavily penalize inbreeding overlap
        score -= (coiPercent * 3.2).coerceAtMost(70.0)
        if (isAlreadyPaired) score -= 22.0
        if (!isHealthy) score -= 30.0
        if (isResting) score -= 10.0
        if (!exactGenderMatch) score -= 12.0
        when {
            hasTargetFilter && hasFocalGenetics -> {
                score = (score * 0.55) + (targetMatchPct.coerceIn(0.0, 100.0) * 0.35) + (sameGeneticsMatchPct.coerceIn(0.0, 100.0) * 0.10)
            }
            hasTargetFilter -> {
                score = (score * 0.65) + (targetMatchPct.coerceIn(0.0, 100.0) * 0.35)
            }
            hasFocalGenetics -> {
                score = (score * 0.52) + (sameGeneticsMatchPct.coerceIn(0.0, 100.0) * 0.48)
            }
        }
        return score.toInt().coerceIn(0, 100)
    }
}
