package com.example.domain

import com.example.data.model.Species

object BirdCatalogHelpers {

    fun isMostCommonSpeciesName(name: String): Boolean {
        val clean = name.trim().lowercase()
        return clean == "zebra finch" ||
            clean.startsWith("zebra finch") ||
            clean == "budgerigar" ||
            clean == "budgie" ||
            clean.contains("budgerigar")
    }

    private fun mostCommonPriority(name: String): Int {
        val clean = name.trim().lowercase()
        return when {
            clean == "zebra finch" -> 0
            clean.startsWith("zebra finch") -> 1
            clean == "budgerigar" || clean == "budgie" || clean.contains("budgerigar") -> 2
            else -> 10
        }
    }

    fun sortSpeciesMostCommonFirst(species: List<Species>): List<Species> {
        return species.sortedWith(
            compareBy<Species> { mostCommonPriority(it.name) }
                .thenBy { it.name.lowercase() }
        )
    }

    fun sortSpeciesNamesMostCommonFirst(names: List<String>): List<String> {
        return names.distinct().sortedWith(
            compareBy<String> { mostCommonPriority(it) }
                .thenBy { it.lowercase() }
        )
    }

    private val zebraFinchMutations = listOf(
        "Normal Grey",
        "Jumbo",
        "Orange",
        "Dutch",
        "English",
        "Bengali",
        "Fawn",
        "White",
        "Pied",
        "Black Cheek",
        "Black Breast",
        "Black Face",
        "Orange Breast",
        "Florida Fancy",
        "Penguin",
        "Isabel",
        "Crested",
        "Chestnut Flanked White",
        "Lightback",
        "Charcoal",
        "Silver",
        "Pastel",
        "Eumo",
        "Yellow Beak"
    )

    private val budgieMutations = listOf(
        "Normal Green",
        "Sky Blue",
        "Cobalt",
        "Mauve",
        "Lutino",
        "Albino",
        "Opaline",
        "Spangle",
        "Dominant Pied",
        "Recessive Pied",
        "Clearflight Pied",
        "Rainbow",
        "Violet",
        "Greywing",
        "Clearwing",
        "Yellowface",
        "Goldenface",
        "Cinnamon",
        "Fallow",
        "Crested",
        "Texas Clearbody",
        "Exhibition / English"
    )

    private val cockatielMutations = listOf(
        "Normal Grey",
        "Lutino",
        "Pied",
        "Pearl",
        "Cinnamon",
        "Whiteface",
        "Albino (Whiteface Lutino)",
        "Emerald / Olive",
        "Fallow",
        "Pastelface",
        "Silver"
    )

    private val lovebirdMutations = listOf(
        "Normal Green",
        "Peach-faced",
        "Lutino",
        "Albino",
        "Pied",
        "Blue / Turquoise",
        "Violet",
        "Opaline",
        "Cinnamon",
        "Creamino",
        "Pallid",
        "Fallow"
    )

    private val gouldianMutations = listOf(
        "Normal (Red/Black/Yellow Head)",
        "Yellow Back",
        "Blue Back",
        "Silver",
        "Pastel",
        "White Breast",
        "Lilac Breast",
        "Australian Yellow"
    )

    private val societyFinchMutations = listOf(
        "Chocolate Self",
        "Chocolate Pied",
        "Fawn",
        "Fawn Pied",
        "Chestnut",
        "White",
        "Crested",
        "Pearl",
        "Grey"
    )

    private val canaryMutations = listOf(
        "Yellow",
        "Red Factor",
        "White",
        "Mosaic",
        "Agate",
        "Isabel",
        "Gloster Corona / Consort",
        "Fife",
        "Lizard"
    )

    private val javaSparrowMutations = listOf(
        "Normal Grey",
        "White",
        "Silver",
        "Fawn",
        "Pastel",
        "Pied",
        "Cream"
    )

    private val ringneckMutations = listOf(
        "Normal Green",
        "Blue",
        "Lutino",
        "Albino",
        "Turquoise",
        "Violet",
        "Lacewing",
        "Cinnamon",
        "Olive",
        "Grey",
        "Pallid",
        "Emerald"
    )

    private val conureMutations = listOf(
        "Normal Green Cheek",
        "Pineapple",
        "Yellow-Sided",
        "Cinnamon",
        "Turquoise",
        "Mooncheek",
        "Mint",
        "Suncheek",
        "Sun Conure",
        "Jenday"
    )

    private val genericFallbackMutations = listOf(
        "Normal / Wild Type",
        "Jumbo",
        "Lutino",
        "Albino",
        "Pied",
        "Pastel",
        "Fawn",
        "Cinnamon",
        "Opaline",
        "Blue",
        "White",
        "Crested"
    )

    fun mutationsForSpecies(species: Species?, speciesName: String): List<String> {
        val clean = (species?.name?.ifBlank { speciesName } ?: speciesName).trim().lowercase()
        val curated = when {
            clean.contains("zebra") -> zebraFinchMutations
            clean.contains("budg") -> budgieMutations
            clean.contains("cockatiel") -> cockatielMutations
            clean.contains("lovebird") || clean.contains("fischer") || clean.contains("masked") -> lovebirdMutations
            clean.contains("gouldian") -> gouldianMutations
            clean.contains("society") || clean.contains("bengalese") -> societyFinchMutations
            clean.contains("canary") -> canaryMutations
            clean.contains("java") -> javaSparrowMutations
            clean.contains("ringneck") -> ringneckMutations
            clean.contains("conure") -> conureMutations
            else -> genericFallbackMutations
        }
        val fromSpecies = (species?.mutations.orEmpty() + species?.varieties.orEmpty())
            .map { it.trim() }
            .filter { it.isNotBlank() }
        return (curated + fromSpecies).distinct()
    }
}
