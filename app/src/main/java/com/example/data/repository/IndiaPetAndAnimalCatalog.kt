package com.example.data.repository

import com.example.data.model.Species

object IndiaPetAndAnimalCatalog {

    fun buildIndiaBirdsAndAnimals(aviaryId: String, uid: String, memberUids: List<String>): List<Pair<String, Species>> {
        val birds = listOf(
            "sp_sun_conure" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Sun Conure",
                scientificName = "Aratinga solstitialis", incubationDays = 23,
                typicalClutchMin = 3, typicalClutchMax = 5, breedingMaturityMonths = 24,
                mutations = listOf("Normal", "Red Factor", "High Yellow", "Pied"),
                varieties = listOf("Standard"),
                nestingRequirements = "Vertical L-shaped wooden nest box (28x28x45 cm) with pine shavings.",
                dietRequirements = "Pellets, sprouted pulses, fresh fruits, greens, soaked seeds, mineral block.",
                breedingSeason = "Winter to Spring in India",
                eggChickDevelopmentNotes = "Chicks fledge around 7-8 weeks and wean at 10-12 weeks.",
                careNotes = "Loud social parrot kept in spacious aviary flights; loves bathing.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_gcc_conure" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Green-Cheeked Conure",
                scientificName = "Pyrrhura molinae", incubationDays = 24,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 18,
                mutations = listOf("Normal", "Yellow-Sided", "Pineapple", "Turquoise", "Cinnamon", "Mint", "Suncheek", "Mooncheek"),
                varieties = listOf("Standard", "High Red"),
                nestingRequirements = "Deep wooden box (25x25x40 cm) with dry wood shavings.",
                dietRequirements = "Pellets, fresh veggies, apple, pomegranate, sprouted grains, cuttlebone.",
                breedingSeason = "Post-Monsoon to Spring",
                eggChickDevelopmentNotes = "Incubation 24 days; hand-feeding common at 2-3 weeks for tame pets.",
                careNotes = "Popular apartment pet parrot in India; quiet compared to Sun Conures.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_umbrella_cockatoo" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Cockatoo",
                scientificName = "Cacatua alba", incubationDays = 28,
                typicalClutchMin = 2, typicalClutchMax = 3, breedingMaturityMonths = 48,
                mutations = listOf("Umbrella White", "Sulphur-Crested", "Goffin's", "Moluccan"),
                varieties = listOf("Umbrella", "Lesser Sulphur-Crested", "Rose-Breasted Galah"),
                nestingRequirements = "Heavy-duty hardwood barrel or box (45x45x75 cm) with chewing branches.",
                dietRequirements = "Formulated large parrot pellets, leafy greens, nuts, vegetables, foraging toys.",
                breedingSeason = "Spring",
                eggChickDevelopmentNotes = "Long weaning window of 14-16 weeks; monitor mate bonding carefully.",
                careNotes = "Requires large flight cage, high enrichment, and low-stress breeding zone.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_macaw" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Macaw",
                scientificName = "Ara ararauna", incubationDays = 27,
                typicalClutchMin = 2, typicalClutchMax = 4, breedingMaturityMonths = 60,
                mutations = listOf("Blue & Gold", "Green-Winged", "Scarlet", "Hahn's", "Harlequin"),
                varieties = listOf("Blue & Gold", "Severe", "Hahn's Mini Macaw"),
                nestingRequirements = "Large reinforced box (60x60x90 cm) in long flight aviary.",
                dietRequirements = "High-fat macaw pellets, walnuts, almonds, palm fruit, fresh veggies & fruits.",
                breedingSeason = "Winter to Spring",
                eggChickDevelopmentNotes = "Eggs hatch at 26-28 days; chicks fledge at ~13 weeks.",
                careNotes = "Requires CITES/legal captive-bred paperwork where applicable and spacious outdoor flight.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_eclectus" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Eclectus Parrot",
                scientificName = "Eclectus roratus", incubationDays = 28,
                typicalClutchMin = 2, typicalClutchMax = 2, breedingMaturityMonths = 36,
                mutations = listOf("Normal (Dimorphic Green/Red)", "Solomon Island", "Vosmaeri"),
                varieties = listOf("Solomon Island", "Grand Eclectus", "Red-Sided"),
                nestingRequirements = "Deep vertical hardwood nest box (35x35x65 cm).",
                dietRequirements = "High fresh fruit & vegetable mash (60%+), sprouted legumes, minimal synthetic dyes.",
                breedingSeason = "Year-round in tropical climates",
                eggChickDevelopmentNotes = "Visual sexing from early pin-feathers; fledge at 11-12 weeks.",
                careNotes = "Hens can become protective of nest box; provide high-fiber fresh diet.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_monk_parakeet" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Monk Parakeet (Quaker)",
                scientificName = "Myiopsitta monachus", incubationDays = 24,
                typicalClutchMin = 4, typicalClutchMax = 8, breedingMaturityMonths = 18,
                mutations = listOf("Normal Green", "Blue", "Lutino", "Albino", "Pallid", "Cobalt"),
                varieties = listOf("Standard"),
                nestingRequirements = "Twig-weaving shelf or enclosed wooden box with willow/neem twigs.",
                dietRequirements = "Small parrot pellets, soaked grains, green chili, vegetables, millet.",
                breedingSeason = "Spring to Monsoon",
                eggChickDevelopmentNotes = "Weaves stick nests; chicks fledge around 6 weeks.",
                careNotes = "Strong talker and weaver; keep stainless latches on cages.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_rainbow_lorikeet" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Rainbow Lorikeet",
                scientificName = "Trichoglossus moluccanus", incubationDays = 25,
                typicalClutchMin = 2, typicalClutchMax = 2, breedingMaturityMonths = 20,
                mutations = listOf("Normal", "Olive", "Lutino", "Cinnamon", "Pied"),
                varieties = listOf("Swainson's", "Red-Collared"),
                nestingRequirements = "L-shaped timber box (25x25x45 cm) with damp-tolerant wood shavings.",
                dietRequirements = "Commercial nectar powder wet/dry, apple, papaya, pollen, hibiscus flowers.",
                breedingSeason = "Spring to Autumn",
                eggChickDevelopmentNotes = "Nectar-feeding species; keep feeding bowls hygienic to prevent sour crop.",
                careNotes = "Playful acrobatic birds; avoid high-fat seed diets.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_bourkes_parakeet" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Bourke's Parakeet",
                scientificName = "Neopsephotus bourkii", incubationDays = 18,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 10,
                mutations = listOf("Normal", "Rosey (Pink)", "Rubino", "Fallow", "Lutino"),
                varieties = listOf("Standard"),
                nestingRequirements = "Small vertical box (18x18x28 cm) with concave base.",
                dietRequirements = "Small millet, canary seed, oats, greens, cuttlebone.",
                breedingSeason = "Spring to Early Summer",
                eggChickDevelopmentNotes = "Gentle twilight-active birds; fledge at 28-30 days.",
                careNotes = "Peaceful enough to house with finches in spacious planted flights.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_eastern_rosella" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Eastern Rosella",
                scientificName = "Platycercus eximius", incubationDays = 20,
                typicalClutchMin = 4, typicalClutchMax = 7, breedingMaturityMonths = 14,
                mutations = listOf("Normal", "Rubino", "Lutino", "Golden Mantle", "Red"),
                varieties = listOf("Golden Mantle", "Crimson"),
                nestingRequirements = "Deep vertical box (25x25x50 cm) with ladder wire inside.",
                dietRequirements = "Medium parakeet mix, fruits, sprouted seeds, leafy greens.",
                breedingSeason = "Spring",
                eggChickDevelopmentNotes = "Chicks fledge at 35 days; aggressive between breeding pairs so keep separate flights.",
                careNotes = "Requires long flight aviaries (2.5m+) for good fertility.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_senegal_parrot" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Senegal Parrot",
                scientificName = "Poicephalus senegalus", incubationDays = 26,
                typicalClutchMin = 3, typicalClutchMax = 4, breedingMaturityMonths = 36,
                mutations = listOf("Yellow-Vented", "Orange-Bellied", "Red-Bellied"),
                varieties = listOf("Standard"),
                nestingRequirements = "Quiet L-shaped box (25x25x45 cm) positioned high in aviary.",
                dietRequirements = "Pellets, nuts, veggies, sprouted beans, cuttlebone.",
                breedingSeason = "Autumn to Winter",
                eggChickDevelopmentNotes = "Shy nesters; avoid frequent nest box disturbance.",
                careNotes = "Quiet, gentle companion parrot very suited to indoor aviaries.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_caique" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Caique Parrot",
                scientificName = "Pionites melanocephalus", incubationDays = 26,
                typicalClutchMin = 2, typicalClutchMax = 4, breedingMaturityMonths = 36,
                mutations = listOf("Black-Headed", "White-Bellied", "Yellow-Thighed"),
                varieties = listOf("Black-Headed", "White-Bellied"),
                nestingRequirements = "Sturdy hardwood box (30x30x50 cm) with clean aspen shavings.",
                dietRequirements = "Pellets, fresh fruits, greens, nuts, soaked grains.",
                breedingSeason = "Spring",
                eggChickDevelopmentNotes = "Chicks fledge around 10 weeks.",
                careNotes = "Energetic clown-like personality; supply wood chews and swings.",
                category = "Parrots & Conures", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_star_finch" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Star Finch",
                scientificName = "Neochmia ruficauda", incubationDays = 14,
                typicalClutchMin = 4, typicalClutchMax = 6, breedingMaturityMonths = 9,
                mutations = listOf("Red-Faced", "Yellow-Faced", "Cinnamon", "Fawn"),
                varieties = listOf("Standard"),
                nestingRequirements = "Semi-open wicker or finch box tucked in brush.",
                dietRequirements = "Small finch seed, sprouted millet, live/dried mealworms, egg food.",
                breedingSeason = "Spring to Monsoon",
                eggChickDevelopmentNotes = "Chicks fledge at 21 days and wean at 38 days.",
                careNotes = "Calm waxbill well suited for Indian warm climate.",
                category = "Finches & Softbills", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_owl_finch" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Owl (Bicheno) Finch",
                scientificName = "Taeniopygia bichenovii", incubationDays = 13,
                typicalClutchMin = 4, typicalClutchMax = 5, breedingMaturityMonths = 8,
                mutations = listOf("Normal Brown", "Fawn", "Black-Rumped", "White-Rumped"),
                varieties = listOf("Standard"),
                nestingRequirements = "Small covered wicker nest or wooden half-open finch box.",
                dietRequirements = "Fine panicum millet, greens, egg food, crushed eggshell.",
                breedingSeason = "Spring through Autumn",
                eggChickDevelopmentNotes = "Sleeps in nests year-round; fledge at 20-22 days.",
                careNotes = "Peaceful small finch popular in collector aviaries.",
                category = "Finches & Softbills", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_fancy_pigeon" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Fancy Pigeon",
                scientificName = "Columba livia domestica", incubationDays = 18,
                typicalClutchMin = 2, typicalClutchMax = 2, breedingMaturityMonths = 6,
                mutations = listOf("White Fantail", "Jacobin", "Lahore", "Shirazi", "King", "Modena", "Frillback", "Pouter"),
                varieties = listOf("Indian Fantail", "Shirazi", "Lahore", "Jacobin", "Mookee"),
                nestingRequirements = "Open wooden pigeon nest bowls (25 cm diameter) with pine straw.",
                dietRequirements = "Mixed grains (wheat, sorghum, peas, maize), pigeon grit, clean water.",
                breedingSeason = "Year-round (peak Oct-Mar in India)",
                eggChickDevelopmentNotes = "Squabs fed crop milk; band at day 7-9; fledge ~28 days.",
                careNotes = "Keep loft dry, ventilated, and protected from predators.",
                category = "Doves & Pigeons", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_silkie_bantam" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Silkie & Ornamental Bantam",
                scientificName = "Gallus gallus domesticus", incubationDays = 21,
                typicalClutchMin = 6, typicalClutchMax = 12, breedingMaturityMonths = 6,
                mutations = listOf("White Silkie", "Black Silkie", "Buff Silkie", "Brahma", "Cochin Bantam", "Polish Crested", "Sebright"),
                varieties = listOf("Bearded Silkie", "Frizzle Bantam", "Giant Brahma"),
                nestingRequirements = "Low floor nest box with clean rice husk or wood shavings.",
                dietRequirements = "Layer/grower poultry mash, greens, grit, oyster shell.",
                breedingSeason = "Year-round",
                eggChickDevelopmentNotes = "Incubate 21 days at 37.5C and 55% humidity; raise chicks in warm brooder.",
                careNotes = "Silkie feathers are not waterproof; shelter from heavy monsoon rain.",
                category = "Poultry & Waterfowl", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_mandarin_duck" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Mandarin & Call Duck",
                scientificName = "Aix galericulata", incubationDays = 29,
                typicalClutchMin = 6, typicalClutchMax = 12, breedingMaturityMonths = 12,
                mutations = listOf("Normal Mandarin", "White Mandarin", "Wood Duck", "White Call Duck"),
                varieties = listOf("Mandarin", "White Call Duck"),
                nestingRequirements = "Elevated duck box with entry ramp and deep pine shavings near clean pond.",
                dietRequirements = "Floating waterfowl pellets, cracked corn, duckweed, chopped greens.",
                breedingSeason = "Spring",
                eggChickDevelopmentNotes = "Ducklings are precocial and require dry non-slip brooders for first week.",
                careNotes = "Provide fresh bathing water daily and predator-proof netted pond enclosures.",
                category = "Poultry & Waterfowl", animalClass = "Bird", predefined = true, createdBy = uid
            ),
            "sp_guinea_fowl" to Species(
                aviaryId = aviaryId, memberUids = memberUids, name = "Guinea Fowl",
                scientificName = "Numida meleagris", incubationDays = 27,
                typicalClutchMin = 8, typicalClutchMax = 18, breedingMaturityMonths = 7,
                mutations = listOf("Pearl Grey", "Lavender", "White", "Pied", "Royal Purple"),
                varieties = listOf("Helmeted"),
                nestingRequirements = "Sheltered ground hide with straw or artificial incubation.",
                dietRequirements = "High-protein gamebird feed, greens, insects, grit.",
                breedingSeason = "Spring to Monsoon",
                eggChickDevelopmentNotes = "Keets hatch day 26-28; keep warm and dry first 4 weeks.",
                careNotes = "Hardy Indian farm/aviary bird; roosts high at night.",
                category = "Poultry & Waterfowl", animalClass = "Bird", predefined = true, createdBy = uid
            )
        )

        return birds
    }
}
