package com.example.domain

import com.example.data.model.Bird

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

data class InbreedingWarning(
    val riskLevel: String,
    val title: String,
    val detail: String,
)

object PedigreeAnalyzer {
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

    fun checkPairingRisk(male: Bird?, female: Bird?, allBirds: List<Bird>): InbreedingWarning? {
        if (male == null || female == null) return null
        if (male.id == female.id) {
            return InbreedingWarning("Critical", "Same Bird Selected", "Male and female cannot be the same bird.")
        }
        if (male.fatherId == female.id || male.motherId == female.id ||
            female.fatherId == male.id || female.motherId == male.id
        ) {
            return InbreedingWarning(
                riskLevel = "High",
                title = "Parent-Offspring Relationship Detected",
                detail = "Recorded pedigree shows a direct parent-offspring link between ${male.displayTitle()} and ${female.displayTitle()}."
            )
        }
        val shareFather = male.fatherId.isNotBlank() && male.fatherId == female.fatherId
        val shareMother = male.motherId.isNotBlank() && male.motherId == female.motherId
        if (shareFather && shareMother) {
            return InbreedingWarning(
                riskLevel = "High",
                title = "Full-Sibling Pairing Warning",
                detail = "Both birds share the same recorded sire and dam."
            )
        }
        if (shareFather || shareMother) {
            return InbreedingWarning(
                riskLevel = "Moderate",
                title = "Half-Sibling Pairing Warning",
                detail = "Recorded pedigree shows one shared parent between this pair."
            )
        }
        val byId = allBirds.associateBy { it.id }
        val maleGrandparents = setOfNotNull(
            byId[male.fatherId]?.fatherId?.takeIf { it.isNotBlank() },
            byId[male.fatherId]?.motherId?.takeIf { it.isNotBlank() },
            byId[male.motherId]?.fatherId?.takeIf { it.isNotBlank() },
            byId[male.motherId]?.motherId?.takeIf { it.isNotBlank() }
        )
        val femaleGrandparents = setOfNotNull(
            byId[female.fatherId]?.fatherId?.takeIf { it.isNotBlank() },
            byId[female.fatherId]?.motherId?.takeIf { it.isNotBlank() },
            byId[female.motherId]?.fatherId?.takeIf { it.isNotBlank() },
            byId[female.motherId]?.motherId?.takeIf { it.isNotBlank() }
        )
        val sharedGp = maleGrandparents.intersect(femaleGrandparents)
        if (sharedGp.isNotEmpty()) {
            return InbreedingWarning(
                riskLevel = "Moderate",
                title = "Shared Grandparent Lineage",
                detail = "Recorded pedigrees share ${sharedGp.size} ancestor(s) at grandparent level."
            )
        }
        return null
    }
}
