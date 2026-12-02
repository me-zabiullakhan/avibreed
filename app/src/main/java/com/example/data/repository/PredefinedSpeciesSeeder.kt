package com.example.data.repository

import com.example.data.model.Species

object PredefinedSpeciesSeeder {
    fun buildDefaultSpecies(aviaryId: String, uid: String, memberUids: List<String>): List<Pair<String, Species>> {
        val core12 = listOf(
            "sp_zebra_finch" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Zebra Finch",
                scientificName = "Taeniopygia guttata", incubationDays = 14,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 6,
                mutations = listOf("Normal Grey", "Fawn", "White", "Pied", "Black Cheek", "Black Breast", "Florida Fancy", "Penguin"),
                varieties = listOf("Standard", "Jumbo Finch", "Exhibition Jumbo", "Timor"),
                nestingRequirements = "Closed cane or small wooden nest box with coconut fiber & soft grass.",
                dietRequirements = "Finch seed mix, spray millet, sprouted seeds, crushed cuttlebone, greens.",
                breedingSeason = "Year-round in controlled aviary",
                eggChickDevelopmentNotes = "Candling visible around day 5. Chicks fledge at 18-21 days; wean at 35 days.",
                careNotes = "Includes Jumbo Finch and Exhibition lines; social flock bird with clean bath dishes.",
                category = "Finches & Softbills", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_society_finch" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Society Finch",
                scientificName = "Lonchura striata domestica", incubationDays = 16,
                typicalClutchMin = 4, typicalClutchMax = 7, breedingMaturityMonths = 6,
                mutations = listOf("Chocolate", "Fawn", "Chestnut", "Crested", "Albino"),
                varieties = listOf("Self", "Pied", "Crested"),
                nestingRequirements = "Wicker basket or finch box lined with soft dry grass and burlap.",
                dietRequirements = "Finch seed mix, egg food during rearing, millet, greens, grit/calcium.",
                breedingSeason = "Spring to Autumn (or controlled indoor)",
                eggChickDevelopmentNotes = "Dedicated parents; chicks fledge at ~22 days and wean around day 40.",
                careNotes = "Calm temperament; often thrives in small colonies or pairs.",
                category = "Finches & Softbills", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_gouldian_finch" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Gouldian Finch",
                scientificName = "Chloebia gouldiae", incubationDays = 15,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 10,
                mutations = listOf("Normal", "Yellow Back", "Blue Back", "Silver"),
                varieties = listOf("Red-headed", "Black-headed", "Yellow-headed"),
                nestingRequirements = "Deep half-open finch box with dry fine grass; minimal disturbance.",
                dietRequirements = "High-protein finch mix, chitted seed, egg food, charcoal, oyster shell.",
                breedingSeason = "Late Autumn to Spring (post-molt)",
                eggChickDevelopmentNotes = "Check luminous gape nodules; fledge at 21 days, color molt at 4-6 months.",
                careNotes = "Draft-sensitive; maintain warm stable conditions and dry housing.",
                category = "Finches & Softbills", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_java_sparrow" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Java Sparrow",
                scientificName = "Lonchura oryzivora", incubationDays = 16,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 9,
                mutations = listOf("Normal Grey", "White", "Silver", "Fawn", "Pied"),
                varieties = listOf("Standard"),
                nestingRequirements = "Medium wooden box (15x15x15 cm) with entrance hole and hay/coco fiber.",
                dietRequirements = "Paddy rice, canary seed, millet, greens, cooked egg food.",
                breedingSeason = "Spring and Autumn",
                eggChickDevelopmentNotes = "Eggs hatch at 14-16 days; chicks fledge around 26-28 days.",
                careNotes = "Needs spacious flight cage; monitor toe nails and bathing access.",
                category = "Finches & Softbills", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_budgerigar" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Budgerigar",
                scientificName = "Melopsittacus undulatus", incubationDays = 18,
                typicalClutchMin = 4, typicalClutchMax = 7, breedingMaturityMonths = 10,
                mutations = listOf("Normal Green", "Sky Blue", "Lutino", "Albino", "Opaline", "Spangle", "Pied", "Rainbow"),
                varieties = listOf("Australian Bush", "Hogoromo", "Exhibition"),
                nestingRequirements = "Wooden budgie nest box with concave wood floor and pine shavings.",
                dietRequirements = "Budgie seed/pellet mix, leafy greens, carrot, cuttlebone, mineral block.",
                breedingSeason = "Spring & Autumn (limit to 2-3 clutches/year)",
                eggChickDevelopmentNotes = "Eggs laid every 48 hours; eyes open day 8; fledge day 30-35.",
                careNotes = "Allow rest periods between clutches to protect hen calcium reserves.",
                category = "Parrots & Conures", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_cockatiel" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Cockatiel",
                scientificName = "Nymphicus hollandicus", incubationDays = 19,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 14,
                mutations = listOf("Normal Grey", "Lutino", "Pearl", "Pied", "Cinnamon", "Whiteface"),
                varieties = listOf("Standard"),
                nestingRequirements = "Vertical wooden box (25x25x35 cm) with clean wood shavings.",
                dietRequirements = "Pellets, cockatiel seed mix, soaked grains, dark greens, calcium.",
                breedingSeason = "Spring to Summer",
                eggChickDevelopmentNotes = "Both parents incubate; chicks fledge around 4-5 weeks, wean at 8 weeks.",
                careNotes = "Provide night-fright dim light in flights and generous perch spacing.",
                category = "Parrots & Conures", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_lovebirds" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Lovebirds",
                scientificName = "Agapornis roseicollis", incubationDays = 23,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 12,
                mutations = listOf("Green", "Lutino", "Dutch Blue", "Pied", "Violet", "Cremino", "Opaline"),
                varieties = listOf("Peach-faced", "Fischer's", "Masked"),
                nestingRequirements = "Sturdy wooden box with fresh willow/palm strips for shredding.",
                dietRequirements = "Small parrot pellets, seed mix, fresh veggies, sprouted pulses, mineral grit.",
                breedingSeason = "Spring to Early Summer",
                eggChickDevelopmentNotes = "Incubation 21-23 days; fledge at ~42 days; separate weaned young promptly.",
                careNotes = "Territorial during breeding; house pairs individually during clutches.",
                category = "Parrots & Conures", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_african_grey" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "African Grey",
                scientificName = "Psittacus erithacus", incubationDays = 28,
                typicalClutchMin = 2, typicalClutchMax = 4, breedingMaturityMonths = 48,
                mutations = listOf("Normal Grey", "Red Factor"),
                varieties = listOf("Congo", "Timneh"),
                nestingRequirements = "Heavy-duty L-shaped or vertical hardwood box (40x40x60 cm) with wood shavings.",
                dietRequirements = "Formulated pellets, high-calcium greens, nuts, soaked legumes, vitamin D3 access.",
                breedingSeason = "Winter to Spring",
                eggChickDevelopmentNotes = "Long developmental window; fledge 11-12 weeks, wean 14-16 weeks.",
                careNotes = "Requires privacy, large aviary flights, enrichment, and calcium monitoring.",
                category = "Parrots & Conures", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_canary" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Canary",
                scientificName = "Serinus canaria domestica", incubationDays = 14,
                typicalClutchMin = 3, typicalClutchMax = 5, breedingMaturityMonths = 10,
                mutations = listOf("Yellow", "Red Factor", "White Recessive", "Mosaic", "Agate"),
                varieties = listOf("Roller", "Gloster", "Fife", "Border", "Lizard"),
                nestingRequirements = "Open cup canary nest pan with felt liner and cotton/jute nesting threads.",
                dietRequirements = "Canary seed mix, egg food, dandelion/broccoli, grit, cuttlebone.",
                breedingSeason = "Spring (photoperiod driven 13-14h light)",
                eggChickDevelopmentNotes = "Candling day 6; ring around day 6-7; fledge day 18, wean day 28-30.",
                careNotes = "Separate aggressive cocks if needed; avoid sudden photoperiod drops.",
                category = "Finches & Softbills", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_diamond_dove" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Diamond Dove",
                scientificName = "Geopelia cuneata", incubationDays = 14,
                typicalClutchMin = 2, typicalClutchMax = 2, breedingMaturityMonths = 6,
                mutations = listOf("Normal Blue-Grey", "Silver", "Brilliant", "Red", "White-rumped"),
                varieties = listOf("Standard"),
                nestingRequirements = "Shallow open wire/wicker basket with pine needles and dry grass.",
                dietRequirements = "Small millet, canary seed, fine grit, crushed eggshell/oyster shell.",
                breedingSeason = "Spring through Autumn",
                eggChickDevelopmentNotes = "Both parents produce crop milk; squabs fledge rapidly at 12-14 days.",
                careNotes = "Peaceful species suitable for planted mixed aviaries.",
                category = "Doves & Pigeons", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_chinese_painted_quail" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Chinese Painted Quail",
                scientificName = "Synoicus chinensis", incubationDays = 17,
                typicalClutchMin = 5, typicalClutchMax = 10, breedingMaturityMonths = 2,
                mutations = listOf("Normal", "Silver", "White", "Cinnamon", "Red Breasted", "Tuxedo"),
                varieties = listOf("Button Quail"),
                nestingRequirements = "Ground-level brush/hideouts with dry grass and soft bedding.",
                dietRequirements = "Gamebird starter/layer crumble, fine finch seeds, mealworms, crushed shell.",
                breedingSeason = "Spring to Autumn",
                eggChickDevelopmentNotes = "Precocial chicks run immediately at hatch; require shallow water pebbles & heat.",
                careNotes = "Low ceiling or padded roof prevents head injury from vertical flushing.",
                category = "Quails & Gamebirds", animalClass = "Bird",
                predefined = true, createdBy = uid
            ),
            "sp_japanese_quail" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Japanese Quail",
                scientificName = "Coturnix japonica", incubationDays = 17,
                typicalClutchMin = 6, typicalClutchMax = 12, breedingMaturityMonths = 2,
                mutations = listOf("Pharaoh", "Italian", "Tuxedo", "Texas A&M White", "Tibetan"),
                varieties = listOf("Standard", "Jumbo Coturnix"),
                nestingRequirements = "Sheltered ground boxes; often incubated artificially for commercial hatches.",
                dietRequirements = "High-protein gamebird feed (20-24%), greens, calcium grit for laying hens.",
                breedingSeason = "Spring to Autumn (or 14-16h light)",
                eggChickDevelopmentNotes = "Precocial chicks hatch day 17-18; brooder 37C decreasing weekly.",
                careNotes = "Maintain 1:3 to 1:5 male-to-female colony ratio to reduce feather picking.",
                category = "Quails & Gamebirds", animalClass = "Bird",
                predefined = true, createdBy = uid
            )
        )
        return core12 + IndiaPetAndAnimalCatalog.buildIndiaBirdsAndAnimals(aviaryId, uid, memberUids)
    }
}
