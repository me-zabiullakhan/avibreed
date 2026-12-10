package com.example.util

import com.example.data.model.Bird
import com.example.data.model.Cage

sealed interface QrScanMatch {
    data class BirdMatch(val bird: Bird) : QrScanMatch
    data class CageMatch(val cage: Cage) : QrScanMatch
    data class Unmatched(val rawText: String) : QrScanMatch
}

object QrPayloadCodec {
    fun encodeCagePayload(cage: Cage): String =
        "AVIBREED|CAGE|${cage.cageNumber.trim()}|${cage.id.trim()}"

    fun encodeBirdPayload(bird: Bird): String =
        "AVIBREED|${bird.birdCode.trim()}|${bird.ringNumber.trim()}|${bird.speciesName.trim()}|${bird.id.trim()}"

    private fun syntheticPublicCode(bird: Bird): String {
        val clean = bird.birdCode.replace(" ", "").trim()
        return if (clean.isNotBlank()) "AVM-${clean.take(10).uppercase()}" else ""
    }

    fun resolvePayload(
        rawPayload: String,
        birds: List<Bird>,
        cages: List<Cage>,
    ): QrScanMatch {
        val raw = rawPayload.trim()
        if (raw.isBlank()) return QrScanMatch.Unmatched(raw)

        // 1. Structured AVIBREED|CAGE|<cageNumber>|<cageId>
        if (raw.startsWith("AVIBREED|CAGE|", ignoreCase = true)) {
            val parts = raw.split("|")
            val cageNumber = parts.getOrNull(2).orEmpty().trim()
            val cageId = parts.getOrNull(3).orEmpty().trim()
            val matchedCage = cages.firstOrNull { c ->
                (cageId.isNotBlank() && c.id.equals(cageId, ignoreCase = true)) ||
                    (cageNumber.isNotBlank() && c.cageNumber.equals(cageNumber, ignoreCase = true))
            }
            if (matchedCage != null) return QrScanMatch.CageMatch(matchedCage)
            return QrScanMatch.Unmatched(raw)
        }

        // 2. Structured AVIBREED|<birdCode>|<ringNumber>|<species>|<birdId>
        if (raw.startsWith("AVIBREED|", ignoreCase = true)) {
            val parts = raw.split("|")
            val code = parts.getOrNull(1).orEmpty().trim()
            val ring = parts.getOrNull(2).orEmpty().trim()
            val birdId = parts.getOrNull(4).orEmpty().trim()
            val matchedBird = birds.firstOrNull { b ->
                val synth = syntheticPublicCode(b)
                (birdId.isNotBlank() && b.id.equals(birdId, ignoreCase = true)) ||
                    (code.isNotBlank() && b.birdCode.equals(code, ignoreCase = true)) ||
                    (code.isNotBlank() && b.publicCode.equals(code, ignoreCase = true)) ||
                    (code.isNotBlank() && synth.equals(code, ignoreCase = true)) ||
                    (ring.isNotBlank() && b.ringNumber.equals(ring, ignoreCase = true))
            }
            if (matchedBird != null) return QrScanMatch.BirdMatch(matchedBird)
            return QrScanMatch.Unmatched(raw)
        }

        // 3. Direct match on bird publicCode, synthetic AVM code, birdCode, ringNumber, or id
        val directBird = birds.firstOrNull { b ->
            val synth = syntheticPublicCode(b)
            (b.publicCode.isNotBlank() && b.publicCode.equals(raw, ignoreCase = true)) ||
                (synth.isNotBlank() && synth.equals(raw, ignoreCase = true)) ||
                (b.birdCode.isNotBlank() && b.birdCode.equals(raw, ignoreCase = true)) ||
                (b.ringNumber.isNotBlank() && b.ringNumber.equals(raw, ignoreCase = true)) ||
                (b.id.isNotBlank() && b.id.equals(raw, ignoreCase = true))
        }
        if (directBird != null) return QrScanMatch.BirdMatch(directBird)

        // 4. Direct match on cage id or cageNumber
        val directCage = cages.firstOrNull { c ->
            (c.id.isNotBlank() && c.id.equals(raw, ignoreCase = true)) ||
                (c.cageNumber.isNotBlank() && c.cageNumber.equals(raw, ignoreCase = true))
        }
        if (directCage != null) return QrScanMatch.CageMatch(directCage)

        // 5. Fallback: URL or embedded AVM- public code / exact bird name
        val embeddedPublicCode = Regex("AVM-[A-Z0-9-]+", RegexOption.IGNORE_CASE)
            .find(raw)?.value
        if (!embeddedPublicCode.isNullOrBlank()) {
            birds.firstOrNull {
                it.publicCode.equals(embeddedPublicCode, ignoreCase = true) ||
                    syntheticPublicCode(it).equals(embeddedPublicCode, ignoreCase = true)
            }?.let {
                return QrScanMatch.BirdMatch(it)
            }
        }

        val nameMatch = birds.firstOrNull {
            it.name.isNotBlank() && it.name.equals(raw, ignoreCase = true)
        }
        if (nameMatch != null) return QrScanMatch.BirdMatch(nameMatch)

        return QrScanMatch.Unmatched(raw)
    }
}
