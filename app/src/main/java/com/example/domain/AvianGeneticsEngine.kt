package com.example.domain

import com.example.data.model.Bird

enum class InheritanceType {
    AUTOSOMAL_RECESSIVE,
    SEX_LINKED_RECESSIVE,
    AUTOSOMAL_DOMINANT,
    CO_DOMINANT
}

data class GeneTrait(
    val id: String,
    val name: String,
    val inheritance: InheritanceType,
    val description: String = "",
)

data class ParentGenetics(
    val visualGenes: List<String> = emptyList(),
    val splitGenes: List<String> = emptyList(),
)

data class ChickOutcome(
    val gender: String, // "Male" or "Female"
    val percentage: Double,
    val visualTraits: List<String>,
    val splitTraits: List<String>,
    val compoundName: String,
    val genotypeCode: String = "",
)

data class GeneticsCalculationResult(
    val speciesName: String,
    val maleOutcomes: List<ChickOutcome>,
    val femaleOutcomes: List<ChickOutcome>,
    val autosexingNotes: List<String>,
    val geneticsSummary: List<String>,
)

object AvianGeneticsEngine {

    // ------------------------------------------------------------------------
    // SPECIES GENE REPOSITORIES
    // ------------------------------------------------------------------------

    private val zebraFinchGenes = listOf(
        // Autosomal Recessive
        GeneTrait("bc", "Black Cheek", InheritanceType.AUTOSOMAL_RECESSIVE, "Flanks and round cheek patches turn pitch black in both sexes."),
        GeneTrait("bb", "Black Breast", InheritanceType.AUTOSOMAL_RECESSIVE, "Enlarged breast bar, elongated cheek patches, and horizontal tail bar lines."),
        GeneTrait("ob", "Orange Breast", InheritanceType.AUTOSOMAL_RECESSIVE, "Breast bar, throat zebra markings, and tail bars transform into vivid fiery orange."),
        GeneTrait("ff", "Florida Fancy", InheritanceType.AUTOSOMAL_RECESSIVE, "Creamy buff body with rich orange cheek and flanks in males; pure cream hen."),
        GeneTrait("ch", "Charcoal", InheritanceType.AUTOSOMAL_RECESSIVE, "Dusky charcoal-black body coloration with muted markings."),
        GeneTrait("pg", "Penguin", InheritanceType.AUTOSOMAL_RECESSIVE, "Solid white breast, belly, and throat with frosted silver-edged wing coverts."),
        GeneTrait("w", "White", InheritanceType.AUTOSOMAL_RECESSIVE, "Pure snowy white plumage throughout with natural bright orange/red beak and legs."),
        GeneTrait("pi", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Random irregular symmetrical or asymmetrical white feather patches."),
        GeneTrait("yb", "Yellow Beak", InheritanceType.AUTOSOMAL_RECESSIVE, "Beak and legs are lemon yellow instead of coral orange/red."),
        GeneTrait("eu", "Eumo", InheritanceType.AUTOSOMAL_RECESSIVE, "Dark grey/black melanin reduction with deep charcoal highlights."),
        GeneTrait("ag", "Agate", InheritanceType.AUTOSOMAL_RECESSIVE, "Diluted body with prominent crisp head and flank striations."),
        GeneTrait("is", "Isabel", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft pastel fawn-grey dilution with delicate flank spotting."),
        // Sex-Linked Recessive (Z-linked)
        GeneTrait("f", "Fawn", InheritanceType.SEX_LINKED_RECESSIVE, "Eumelanin converts to warm phaeomelanin brown/cinnamon throughout."),
        GeneTrait("cfw", "Chestnut Flanked White", InheritanceType.SEX_LINKED_RECESSIVE, "Pure white body with striking chestnut flanks, cheek patch, and tail bars."),
        GeneTrait("lb", "Lightback", InheritanceType.SEX_LINKED_RECESSIVE, "Diluted silvery-grey back with intense bright white chest and cheeks."),
        // Autosomal Dominant / Incomplete Dominant
        GeneTrait("DS", "Dominant Silver", InheritanceType.AUTOSOMAL_DOMINANT, "Silvery powder blue-grey body color; single factor is dilute, double factor is very pale."),
        GeneTrait("BF", "Black Face", InheritanceType.AUTOSOMAL_DOMINANT, "Black melanin expands between beak and breast bar covering the face."),
        GeneTrait("Cr", "Crested", InheritanceType.AUTOSOMAL_DOMINANT, "Circular crest rosette radiating from the center of the crown.")
    )

    private val budgieGenes = listOf(
        // Autosomal Recessive
        GeneTrait("b", "Blue", InheritanceType.AUTOSOMAL_RECESSIVE, "Suppresses yellow psittacin pigment, turning green birds into sky blue/cobalt/white."),
        GeneTrait("rp", "Recessive Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Solid patches of yellow/white with plum eyes that never develop white iris rings."),
        GeneTrait("fa", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft cinnamon-brown markings with distinctive ruby-red eyes."),
        GeneTrait("gw", "Greywing", InheritanceType.AUTOSOMAL_RECESSIVE, "Wing markings diluted to smoky mid-grey with ~50% body color intensity."),
        GeneTrait("cw", "Clearwing", InheritanceType.AUTOSOMAL_RECESSIVE, "Pure unmarked wings with 90-100% full, rich body color."),
        GeneTrait("dil", "Dilute", InheritanceType.AUTOSOMAL_RECESSIVE, "Both wing markings and body color are heavily diluted to pastel shades."),
        // Sex-Linked Recessive (Z-linked)
        GeneTrait("cin", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Dark melanin replaced by warm cinnamon-brown markings with plum eyes at hatch."),
        GeneTrait("ino", "Ino (Lutino / Albino)", InheritanceType.SEX_LINKED_RECESSIVE, "Total melanin absence with red eyes; golden Lutino in green, pure Albino in blue."),
        GeneTrait("op", "Opaline", InheritanceType.SEX_LINKED_RECESSIVE, "Wing markings reverse with clear 'V' mantle area showing body color on wing coverts."),
        GeneTrait("tcb", "Texas Clearbody", InheritanceType.SEX_LINKED_RECESSIVE, "Wings show subtle dark-to-light gradient with clear white or yellow body."),
        GeneTrait("sl", "Slate", InheritanceType.SEX_LINKED_RECESSIVE, "Deep slate greyish-blue wash across body and tail."),
        // Autosomal Dominant / Co-Dominant
        GeneTrait("DP", "Dominant Pied", InheritanceType.AUTOSOMAL_DOMINANT, "Clear band across chest and clear wing patches with normal iris rings."),
        GeneTrait("Sp", "Spangle", InheritanceType.AUTOSOMAL_DOMINANT, "SF has delicate black wing edgings; DF Spangle is pure solid yellow or white!"),
        GeneTrait("YF1", "Yellowface Type I", InheritanceType.AUTOSOMAL_DOMINANT, "Bright yellow face mask on an otherwise sky blue or cobalt body."),
        GeneTrait("YF2", "Yellowface Type II", InheritanceType.AUTOSOMAL_DOMINANT, "Yellow face that spreads across body feathers creating seafoam or turquoise shades."),
        GeneTrait("GF", "Goldenface", InheritanceType.AUTOSOMAL_DOMINANT, "Deep buttercup golden-yellow mask that creates intense emerald-like body hues."),
        GeneTrait("D", "Dark Factor", InheritanceType.CO_DOMINANT, "Single Factor (Dark Green / Cobalt), Double Factor (Olive / Mauve)."),
        GeneTrait("G", "Dominant Grey", InheritanceType.AUTOSOMAL_DOMINANT, "Converts green to grey-green or blue to pure solid slate grey with black cheek patches."),
        GeneTrait("V", "Violet", InheritanceType.AUTOSOMAL_DOMINANT, "Adds intense electric violet sheen to body color; stunning on cobalt."),
        GeneTrait("Cr", "Crested", InheritanceType.AUTOSOMAL_DOMINANT, "Tuft, half-crest, or full circular rosette crest on head.")
    )

    private val cockatielGenes = listOf(
        // Autosomal Recessive
        GeneTrait("wf", "Whiteface", InheritanceType.AUTOSOMAL_RECESSIVE, "Completely eliminates yellow and orange psittacin; males get pure snow-white face."),
        GeneTrait("pd", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Variable clear yellow/white patches across flight feathers, tail, and crest."),
        GeneTrait("fa", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Light cinnamon-silver wash with prominent pink/ruby red eyes and pink feet."),
        GeneTrait("pf", "Pastelface", InheritanceType.AUTOSOMAL_RECESSIVE, "Dilutes orange cheek patch to soft pastel peach/yellow-orange."),
        GeneTrait("em", "Emerald (Olive)", InheritanceType.AUTOSOMAL_RECESSIVE, "Distinctive suffused yellowish-grey giving a soft olive-green tone with spangle pattern."),
        GeneTrait("rs", "Recessive Silver", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft pewter silver-grey body with dark ruby eyes and pale legs."),
        // Sex-Linked Recessive (Z-linked)
        GeneTrait("lu", "Lutino", InheritanceType.SEX_LINKED_RECESSIVE, "Eliminates all dark melanin; pure yellow/white with orange cheeks and ruby red eyes."),
        GeneTrait("cn", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Grey melanin is replaced by rich warm cocoa brown; eyes hatch plum-colored."),
        GeneTrait("pr", "Pearl", InheritanceType.SEX_LINKED_RECESSIVE, "Feathers scalloped with white or yellow lace; mature males often molt to grey."),
        GeneTrait("slyc", "Sex-Linked Yellowcheek", InheritanceType.SEX_LINKED_RECESSIVE, "Cheek patches are golden yellow instead of orange (Z-linked)."),
        // Autosomal Dominant
        GeneTrait("DS", "Dominant Silver", InheritanceType.AUTOSOMAL_DOMINANT, "Metallic gunmetal silver body with contrasting jet-black head crest; SF and DF expressions."),
        GeneTrait("DYC", "Dominant Yellowcheek", InheritanceType.AUTOSOMAL_DOMINANT, "Dominant inheritance of clear yellow cheek patches.")
    )

    private val lovebirdGenes = listOf(
        // Autosomal Recessive
        GeneTrait("bl", "Blue (Turquoise)", InheritanceType.AUTOSOMAL_RECESSIVE, "Reduces yellow pigment by ~90%, producing gorgeous turquoise-blue body."),
        GeneTrait("aq", "Aqua", InheritanceType.AUTOSOMAL_RECESSIVE, "Intermediate ~50% reduction in yellow, producing sea-green aqua coloration."),
        GeneTrait("rp", "Recessive Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Patches of clear yellow/white with clear toenails and beak."),
        GeneTrait("fa", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft beige-cinnamon body with pink/red eyes."),
        GeneTrait("bf", "Bronze Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Warm golden-brown melanin with deep garnet-red eyes."),
        GeneTrait("mb", "Marbled (Edged Dilute)", InheritanceType.AUTOSOMAL_RECESSIVE, "Wing feathers have dark rims with soft dilute centers."),
        // Sex-Linked Recessive (Z-linked)
        GeneTrait("ino", "Ino (Lutino)", InheritanceType.SEX_LINKED_RECESSIVE, "Total dark melanin loss; pure golden yellow with fire-red face and red eyes."),
        GeneTrait("cin", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Warm cocoa-brown flight feathers replacing black, with hazel/plum eyes."),
        GeneTrait("op", "Opaline", InheritanceType.SEX_LINKED_RECESSIVE, "Red/orange face color extends across crown, nape, and mantle; clean tail feathers."),
        GeneTrait("pal", "Pallid", InheritanceType.SEX_LINKED_RECESSIVE, "Intermediate melanin reduction with soft cream-yellow wash and greyish flights."),
        // Autosomal Dominant / Incomplete Dominant
        GeneTrait("DP", "Dominant Pied", InheritanceType.AUTOSOMAL_DOMINANT, "Bold yellow or white splash bands across flight feathers and abdomen."),
        GeneTrait("D", "Dark Factor", InheritanceType.CO_DOMINANT, "SF (Jade / Cobalt), DF (Olive / Mauve); deepens overall plumage."),
        GeneTrait("V", "Violet", InheritanceType.AUTOSOMAL_DOMINANT, "Vibrant violet factor; most intensely expressed on cobalt birds."),
        GeneTrait("OF", "Orange-Faced", InheritanceType.AUTOSOMAL_RECESSIVE, "Red peach face turns glowing bright pumpkin orange.")
    )

    private val gouldianGenes = listOf(
        GeneTrait("RH", "Red Head", InheritanceType.SEX_LINKED_RECESSIVE, "Classic ruby red facial mask (dominant over black head in Z-chromosome)."),
        GeneTrait("BH", "Black Head", InheritanceType.SEX_LINKED_RECESSIVE, "Deep velvet black facial mask."),
        GeneTrait("yh", "Yellow (Orange) Head", InheritanceType.AUTOSOMAL_RECESSIVE, "Suppresses red tip pigment turning mask golden-orange/yellow."),
        GeneTrait("wb", "White Breast", InheritanceType.AUTOSOMAL_RECESSIVE, "Transforms purple breast into clean brilliant pure white."),
        GeneTrait("lb", "Lilac Breast", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft pastel lilac/lavender breast coloration."),
        GeneTrait("bl", "Blue Back", InheritanceType.AUTOSOMAL_RECESSIVE, "Suppresses all yellow, leaving sky blue back, salmon/cream mask, and white breast."),
        GeneTrait("Pa", "Pastel Back", InheritanceType.CO_DOMINANT, "SF males are lime-yellow; DF males and hens are bright golden yellow."),
        GeneTrait("ay", "Australian Yellow", InheritanceType.AUTOSOMAL_RECESSIVE, "Autosomal dilution of body melanin to rich golden yellow.")
    )

    private val canaryGenes = listOf(
        GeneTrait("ag", "Agate", InheritanceType.SEX_LINKED_RECESSIVE, "Melanin reduced to narrow, distinct dark grey pencil strokes on clear ground."),
        GeneTrait("is", "Isabel", InheritanceType.SEX_LINKED_RECESSIVE, "Warm beige/fawn melanin penciling on bright lipochrome background."),
        GeneTrait("br", "Brown", InheritanceType.SEX_LINKED_RECESSIVE, "Black eumelanin converts entirely to rich cinnamon-brown."),
        GeneTrait("sat", "Satinet", InheritanceType.SEX_LINKED_RECESSIVE, "Clear wings and body with fine brown striations and ruby-red eyes."),
        GeneTrait("pas", "Pastel", InheritanceType.SEX_LINKED_RECESSIVE, "Soft diffused dilution of black and brown melanins."),
        GeneTrait("op", "Opal", InheritanceType.AUTOSOMAL_RECESSIVE, "Optical reversal of melanin giving a bluish-grey appearance under light."),
        GeneTrait("ph", "Phaeo", InheritanceType.AUTOSOMAL_RECESSIVE, "Central eumelanin suppressed, leaving rich reddish-brown scale pattern with red eyes."),
        GeneTrait("rf", "Red Factor", InheritanceType.AUTOSOMAL_DOMINANT, "Capable of metabolizing canthaxanthin into intense red plumage."),
        GeneTrait("w_rec", "Recessive White", InheritanceType.AUTOSOMAL_RECESSIVE, "Complete suppression of all lipochrome yellow, leaving pure chalky white."),
        GeneTrait("w_dom", "Dominant White", InheritanceType.AUTOSOMAL_DOMINANT, "White ground color with faint yellow tinges on edge of flight feathers."),
        GeneTrait("int", "Intensive (Frost-Free)", InheritanceType.AUTOSOMAL_DOMINANT, "Color reaches the very edge of every feather; vibrant and silky."),
        GeneTrait("cr", "Crested (Corona)", InheritanceType.AUTOSOMAL_DOMINANT, "Circular crest crown radiating from central point (lethal in double factor).")
    )

    private val ringneckGenes = listOf(
        GeneTrait("bl", "Blue", InheritanceType.AUTOSOMAL_RECESSIVE, "Eliminates yellow psittacin, turning green to vibrant sky blue."),
        GeneTrait("tq", "Turquoise", InheritanceType.AUTOSOMAL_RECESSIVE, "Partial psittacin reduction producing teal/turquoise body hues."),
        GeneTrait("pd", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Clear patches of yellow or white across flights and body."),
        GeneTrait("fa", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Diluted body with cinnamon flight feathers and ruby-red eyes."),
        GeneTrait("ino", "Ino (Lutino / Albino)", InheritanceType.SEX_LINKED_RECESSIVE, "Lutino in green series, pure Albino in blue series; red eyes."),
        GeneTrait("cin", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Brownish flight feathers with plum eyes at hatching."),
        GeneTrait("pal", "Pallid (Lacewing)", InheritanceType.SEX_LINKED_RECESSIVE, "Soft pastel yellow/cream with delicate grey wing lacework."),
        GeneTrait("op", "Opaline", InheritanceType.SEX_LINKED_RECESSIVE, "Head color spreads into mantle; clear tail with distinctive wing bars."),
        GeneTrait("gy", "Grey Factor", InheritanceType.AUTOSOMAL_DOMINANT, "Grey-Green in green series; pure slate grey in blue series."),
        GeneTrait("D", "Dark Factor", InheritanceType.CO_DOMINANT, "Single factor (Dark Green / Cobalt), double factor (Olive / Mauve)."),
        GeneTrait("V", "Violet", InheritanceType.AUTOSOMAL_DOMINANT, "Deep violet wash, most vivid on cobalt birds.")
    )

    private val conureGenes = listOf(
        GeneTrait("cin", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Feathers turn bronze-green with pale beak, legs, and plum eyes at hatch."),
        GeneTrait("ys", "Yellow-Sided (Opaline)", InheritanceType.SEX_LINKED_RECESSIVE, "Vibrant red and bright yellow breast and flanks with dark flight feathers."),
        GeneTrait("tq", "Turquoise", InheritanceType.AUTOSOMAL_RECESSIVE, "Removes yellow and red; blue-green body with steel grey tail."),
        GeneTrait("dil", "Dilute", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft pale lime-green dilution across the entire body."),
        GeneTrait("fa", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Warm pastel dilution with red eyes."),
        GeneTrait("mi", "Mint", InheritanceType.AUTOSOMAL_RECESSIVE, "Turquoise combined with Dilute; delicate silvery seafoam mint."),
        GeneTrait("sc", "Suncheek", InheritanceType.AUTOSOMAL_RECESSIVE, "Compound variety: Pineapple (Cinnamon + Yellow-Sided) + Dilute! Pure golden-yellow and scarlet red."),
        GeneTrait("mc", "Mooncheek", InheritanceType.AUTOSOMAL_RECESSIVE, "Compound variety: Turquoise + Pineapple + Dilute! Ethereal ice-white/platinum body with pastel apricot tints.")
    )

    private val societyFinchGenes = listOf(
        GeneTrait("ch", "Chocolate Self", InheritanceType.AUTOSOMAL_RECESSIVE, "Deep solid chocolate brown with fish-scale belly penciling."),
        GeneTrait("f", "Fawn", InheritanceType.AUTOSOMAL_RECESSIVE, "Warm reddish-chestnut brown."),
        GeneTrait("w", "White", InheritanceType.AUTOSOMAL_RECESSIVE, "Solid pure white plumage throughout."),
        GeneTrait("pi", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Irregular white patches mixed with chocolate or fawn."),
        GeneTrait("cr", "Crested", InheritanceType.AUTOSOMAL_DOMINANT, "Circular head crest."),
        GeneTrait("gy", "Grey", InheritanceType.AUTOSOMAL_RECESSIVE, "Smoky silver-grey body with dark grey markings.")
    )

    private val javaSparrowGenes = listOf(
        GeneTrait("w", "White", InheritanceType.AUTOSOMAL_RECESSIVE, "Pure white with bright coral red beak and eye-rings."),
        GeneTrait("f", "Fawn", InheritanceType.AUTOSOMAL_RECESSIVE, "Warm beige/fawn body with chocolate cap."),
        GeneTrait("sv", "Silver", InheritanceType.AUTOSOMAL_RECESSIVE, "Soft pastel silver-grey with dark head cap."),
        GeneTrait("pi", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "White throat band or patches."),
        GeneTrait("ag", "Agate", InheritanceType.AUTOSOMAL_RECESSIVE, "Reduced eumelanin with highlighted breast feathering.")
    )

    private val quailGenes = listOf(
        GeneTrait("it", "Italian / Golden", InheritanceType.AUTOSOMAL_DOMINANT, "Golden wheat-yellow plumage with dark brown flecking."),
        GeneTrait("ti", "Tibetan (British Range)", InheritanceType.CO_DOMINANT, "Deep rich chocolate-mahogany dark brown."),
        GeneTrait("tux", "Tuxedo", InheritanceType.CO_DOMINANT, "Crisp white bib, belly, and throat with dark Tibetan back."),
        GeneTrait("wh", "Texas A&M White", InheritanceType.AUTOSOMAL_RECESSIVE, "Pure white body with tiny black crown dots."),
        GeneTrait("sv", "Silver", InheritanceType.AUTOSOMAL_RECESSIVE, "Pale lavender-silver body with dark eyes."),
        GeneTrait("rb", "Red Breast", InheritanceType.AUTOSOMAL_RECESSIVE, "Rich mahogany red-orange breast feathering.")
    )

    private val genericGenes = listOf(
        GeneTrait("rec_blue", "Blue Factor", InheritanceType.AUTOSOMAL_RECESSIVE, "Suppresses yellow pigment producing blue/white tones."),
        GeneTrait("rec_pied", "Pied", InheritanceType.AUTOSOMAL_RECESSIVE, "Clear white or yellow patches."),
        GeneTrait("rec_white", "White", InheritanceType.AUTOSOMAL_RECESSIVE, "Complete white plumage."),
        GeneTrait("rec_fallow", "Fallow", InheritanceType.AUTOSOMAL_RECESSIVE, "Diluted plumage with ruby-red eyes."),
        GeneTrait("sl_ino", "Ino (Lutino / Albino)", InheritanceType.SEX_LINKED_RECESSIVE, "Sex-linked complete melanin reduction with red eyes."),
        GeneTrait("sl_cin", "Cinnamon", InheritanceType.SEX_LINKED_RECESSIVE, "Sex-linked cocoa-brown melanin conversion."),
        GeneTrait("sl_op", "Opaline", InheritanceType.SEX_LINKED_RECESSIVE, "Sex-linked pattern redistribution."),
        GeneTrait("dom_pied", "Dominant Pied", InheritanceType.AUTOSOMAL_DOMINANT, "Dominant clear flight and breast bands."),
        GeneTrait("dom_dark", "Dark Factor", InheritanceType.CO_DOMINANT, "Single factor / Double factor deepening of body color."),
        GeneTrait("dom_cr", "Crested", InheritanceType.AUTOSOMAL_DOMINANT, "Circular crown crest rosette.")
    )

    fun genesForSpecies(speciesName: String): List<GeneTrait> {
        val clean = speciesName.trim().lowercase()
        return when {
            clean.contains("zebra") -> zebraFinchGenes
            clean.contains("budg") -> budgieGenes
            clean.contains("cockatiel") -> cockatielGenes
            clean.contains("lovebird") || clean.contains("fischer") || clean.contains("masked") -> lovebirdGenes
            clean.contains("gouldian") -> gouldianGenes
            clean.contains("canary") -> canaryGenes
            clean.contains("ringneck") -> ringneckGenes
            clean.contains("conure") -> conureGenes
            clean.contains("society") || clean.contains("bengalese") -> societyFinchGenes
            clean.contains("java") -> javaSparrowGenes
            clean.contains("quail") -> quailGenes
            else -> genericGenes
        }
    }

    // ------------------------------------------------------------------------
    // CORE GENETICS INHERITANCE ENGINE (PUNNETT & ZW ASSORTMENT)
    // ------------------------------------------------------------------------

    private data class GeneOutcome(
        val isVisual: Boolean,
        val isSplit: Boolean,
        val probability: Double,
        val geneName: String,
    )

    private fun calculateGeneOffspring(
        gene: GeneTrait,
        fatherVisual: Boolean,
        fatherSplit: Boolean,
        motherVisual: Boolean,
        motherSplit: Boolean,
        gender: String, // "Male" or "Female"
    ): List<GeneOutcome> {
        val name = gene.name
        return when (gene.inheritance) {
            InheritanceType.AUTOSOMAL_RECESSIVE -> {
                // Both sexes inherit the same for autosomal genes
                when {
                    fatherVisual && motherVisual -> listOf(
                        GeneOutcome(isVisual = true, isSplit = false, probability = 1.0, geneName = name)
                    )
                    (fatherVisual && motherSplit) || (fatherSplit && motherVisual) -> listOf(
                        GeneOutcome(isVisual = true, isSplit = false, probability = 0.50, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name)
                    )
                    (fatherVisual && !motherSplit && !motherVisual) || (!fatherSplit && !fatherVisual && motherVisual) -> listOf(
                        GeneOutcome(isVisual = false, isSplit = true, probability = 1.0, geneName = name)
                    )
                    fatherSplit && motherSplit -> listOf(
                        GeneOutcome(isVisual = true, isSplit = false, probability = 0.25, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = false, probability = 0.25, geneName = name)
                    )
                    fatherSplit && !motherSplit && !motherVisual -> listOf(
                        GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = false, probability = 0.50, geneName = name)
                    )
                    !fatherSplit && !fatherVisual && motherSplit -> listOf(
                        GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = false, probability = 0.50, geneName = name)
                    )
                    else -> listOf(
                        GeneOutcome(isVisual = false, isSplit = false, probability = 1.0, geneName = name)
                    )
                }
            }

            InheritanceType.SEX_LINKED_RECESSIVE -> {
                // Avian: Male is ZZ, Female is ZW. Mother cannot be split!
                if (gender == "Male") {
                    // Male chicks receive Z from Father and Z from Mother
                    when {
                        fatherVisual && motherVisual -> listOf(
                            GeneOutcome(isVisual = true, isSplit = false, probability = 1.0, geneName = name)
                        )
                        fatherVisual && !motherVisual -> listOf(
                            GeneOutcome(isVisual = false, isSplit = true, probability = 1.0, geneName = name)
                        )
                        fatherSplit && motherVisual -> listOf(
                            GeneOutcome(isVisual = true, isSplit = false, probability = 0.50, geneName = name),
                            GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name)
                        )
                        fatherSplit && !motherVisual -> listOf(
                            GeneOutcome(isVisual = false, isSplit = true, probability = 0.50, geneName = name),
                            GeneOutcome(isVisual = false, isSplit = false, probability = 0.50, geneName = name)
                        )
                        !fatherVisual && !fatherSplit && motherVisual -> listOf(
                            GeneOutcome(isVisual = false, isSplit = true, probability = 1.0, geneName = name)
                        )
                        else -> listOf(
                            GeneOutcome(isVisual = false, isSplit = false, probability = 1.0, geneName = name)
                        )
                    }
                } else {
                    // Female chicks receive Z from Father and W from Mother.
                    // Their visual sex-linked phenotype depends ONLY on Father's Z!
                    when {
                        fatherVisual -> listOf(
                            GeneOutcome(isVisual = true, isSplit = false, probability = 1.0, geneName = name)
                        )
                        fatherSplit -> listOf(
                            GeneOutcome(isVisual = true, isSplit = false, probability = 0.50, geneName = name),
                            GeneOutcome(isVisual = false, isSplit = false, probability = 0.50, geneName = name)
                        )
                        else -> listOf(
                            GeneOutcome(isVisual = false, isSplit = false, probability = 1.0, geneName = name)
                        )
                    }
                }
            }

            InheritanceType.AUTOSOMAL_DOMINANT, InheritanceType.CO_DOMINANT -> {
                // Dominant genes cannot be split.
                when {
                    fatherVisual && motherVisual -> listOf(
                        GeneOutcome(isVisual = true, isSplit = false, probability = 0.75, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = false, probability = 0.25, geneName = name)
                    )
                    fatherVisual || motherVisual -> listOf(
                        GeneOutcome(isVisual = true, isSplit = false, probability = 0.50, geneName = name),
                        GeneOutcome(isVisual = false, isSplit = false, probability = 0.50, geneName = name)
                    )
                    else -> listOf(
                        GeneOutcome(isVisual = false, isSplit = false, probability = 1.0, geneName = name)
                    )
                }
            }
        }
    }

    /**
     * Executes multi-locus Punnett expansion across all active traits for the specified gender.
     */
    private fun computeGenderOutcomes(
        speciesName: String,
        activeGenes: List<GeneTrait>,
        father: ParentGenetics,
        mother: ParentGenetics,
        gender: String,
    ): List<ChickOutcome> {
        val fVis = father.visualGenes.map { it.trim().lowercase() }.toSet()
        val fSpl = father.splitGenes.map { it.trim().lowercase() }.toSet()
        val mVis = mother.visualGenes.map { it.trim().lowercase() }.toSet()
        val mSpl = mother.splitGenes.map { it.trim().lowercase() }.toSet()

        val relevantGenes = activeGenes.filter { g ->
            val id = g.id.lowercase()
            val nm = g.name.lowercase()
            fVis.contains(id) || fVis.contains(nm) ||
                fSpl.contains(id) || fSpl.contains(nm) ||
                mVis.contains(id) || mVis.contains(nm) ||
                mSpl.contains(id) || mSpl.contains(nm)
        }

        if (relevantGenes.isEmpty()) {
            return listOf(
                ChickOutcome(
                    gender = gender,
                    percentage = 100.0,
                    visualTraits = listOf("Normal / Wild Type"),
                    splitTraits = emptyList(),
                    compoundName = "Normal (${speciesName.ifBlank { "Bird" }})",
                    genotypeCode = "Wild-type"
                )
            )
        }

        // Generate independent distribution per gene
        val perGeneDistributions = relevantGenes.map { gene ->
            val id = gene.id.lowercase()
            val nm = gene.name.lowercase()
            val fIsVis = fVis.contains(id) || fVis.contains(nm)
            val fIsSpl = fSpl.contains(id) || fSpl.contains(nm)
            val mIsVis = mVis.contains(id) || mVis.contains(nm)
            val mIsSpl = mSpl.contains(id) || mSpl.contains(nm)
            calculateGeneOffspring(gene, fIsVis, fIsSpl, mIsVis, mIsSpl, gender)
        }

        // Cartesian product of all independent gene loci
        var combinations = listOf(Pair(emptyList<GeneOutcome>(), 1.0))
        for (dist in perGeneDistributions) {
            val next = mutableListOf<Pair<List<GeneOutcome>, Double>>()
            for (comb in combinations) {
                for (opt in dist) {
                    val p = comb.second * opt.probability
                    if (p > 0.0001) {
                        next.add(Pair(comb.first + opt, p))
                    }
                }
            }
            combinations = next
        }

        // Group identical visual & split combos and sum percentages
        val grouped = combinations.groupBy { entry ->
            val vis = entry.first.filter { it.isVisual }.map { it.geneName }.sorted()
            val spl = entry.first.filter { it.isSplit }.map { it.geneName }.sorted()
            Pair(vis, spl)
        }

        return grouped.map { (key, entries) ->
            val totalProb = entries.sumOf { it.second } * 100.0
            val visualList = if (key.first.isEmpty()) listOf("Normal") else key.first
            val splitList = key.second
            val compound = resolveCompoundName(speciesName, visualList, gender)
            ChickOutcome(
                gender = gender,
                percentage = Math.round(totalProb * 10.0) / 10.0,
                visualTraits = visualList,
                splitTraits = splitList,
                compoundName = compound,
                genotypeCode = (visualList + splitList.map { "/$it" }).joinToString(" ")
            )
        }.sortedByDescending { it.percentage }
    }

    fun calculate(
        speciesName: String,
        father: ParentGenetics,
        mother: ParentGenetics,
    ): GeneticsCalculationResult {
        val geneRepo = genesForSpecies(speciesName)
        val maleOutcomes = computeGenderOutcomes(speciesName, geneRepo, father, mother, "Male")
        val femaleOutcomes = computeGenderOutcomes(speciesName, geneRepo, father, mother, "Female")

        val autosexingNotes = mutableListOf<String>()
        val fVis = father.visualGenes.map { it.trim().lowercase() }.toSet()
        val fSpl = father.splitGenes.map { it.trim().lowercase() }.toSet()
        val mVis = mother.visualGenes.map { it.trim().lowercase() }.toSet()

        // Check for sex-linked autosexing opportunities
        geneRepo.filter { it.inheritance == InheritanceType.SEX_LINKED_RECESSIVE }.forEach { slGene ->
            val id = slGene.id.lowercase()
            val nm = slGene.name.lowercase()
            val fatherHasVisual = fVis.contains(id) || fVis.contains(nm)
            val motherHasVisual = mVis.contains(id) || mVis.contains(nm)

            if (fatherHasVisual && !motherHasVisual) {
                autosexingNotes.add("100% Autosexing Clutch: Father is visual ${slGene.name}. All visual ${slGene.name} chicks are GUARANTEED FEMALES (daughters), and all normal-appearing chicks are carrier MALES!")
            } else if (!fatherHasVisual && (fSpl.contains(id) || fSpl.contains(nm)) && !motherHasVisual) {
                autosexingNotes.add("Sex-Linked Marker: Father carries split ${slGene.name}. Any chick that hatches visual ${slGene.name} is GUARANTEED FEMALE.")
            }
        }

        val geneticsSummary = mutableListOf<String>()
        val totalActiveTraits = (father.visualGenes + father.splitGenes + mother.visualGenes + mother.splitGenes).distinct().size
        geneticsSummary.add("Analyzed $totalActiveTraits mutation loci across avian ZZ/ZW chromosome assortment.")
        if (autosexingNotes.isEmpty()) {
            geneticsSummary.add("Both sexes inherit autosomal recessive traits with equal probabilities.")
        }

        return GeneticsCalculationResult(
            speciesName = speciesName,
            maleOutcomes = maleOutcomes,
            femaleOutcomes = femaleOutcomes,
            autosexingNotes = autosexingNotes,
            geneticsSummary = geneticsSummary
        )
    }

    // ------------------------------------------------------------------------
    // COMPOUND MUTATION & COLOR NAMING RESOLVER
    // ------------------------------------------------------------------------

    fun resolveCompoundName(speciesName: String, visualTraits: List<String>, gender: String): String {
        val traitsLower = visualTraits.map { it.trim().lowercase() }.toSet()
        val cleanSp = speciesName.trim().lowercase()

        when {
            // Cockatiel Compound Varieties
            cleanSp.contains("cockatiel") -> {
                val hasWf = traitsLower.any { it.contains("whiteface") }
                val hasLutino = traitsLower.any { it.contains("lutino") }
                val hasPearl = traitsLower.any { it.contains("pearl") }
                val hasPied = traitsLower.any { it.contains("pied") }
                val hasCinnamon = traitsLower.any { it.contains("cinnamon") }
                return when {
                    hasWf && hasLutino && hasPearl && hasPied -> "Albino Pied Pearl"
                    hasWf && hasLutino && hasPearl -> "Albino Pearl"
                    hasWf && hasLutino -> "Albino (Whiteface Lutino)"
                    hasWf && hasCinnamon && hasPearl -> "Cinnamon Whiteface Pearl"
                    hasWf && hasCinnamon -> "Cinnamon Whiteface"
                    hasLutino && hasPearl && hasPied -> "Lutino Pearl Pied"
                    hasLutino && hasPearl -> "Lutino Pearl"
                    hasCinnamon && hasPearl -> "Cinnamon Pearl"
                    visualTraits.isEmpty() || traitsLower.contains("normal") -> "Normal Grey"
                    else -> visualTraits.joinToString(" ")
                }
            }

            // Budgerigar Compound Varieties
            cleanSp.contains("budg") -> {
                val hasBlue = traitsLower.any { it.contains("blue") }
                val hasIno = traitsLower.any { it.contains("ino") || it.contains("albino") || it.contains("lutino") }
                val hasYf = traitsLower.any { it.contains("yellowface") || it.contains("goldenface") }
                val hasOpaline = traitsLower.any { it.contains("opaline") }
                val hasSpangle = traitsLower.any { it.contains("spangle") }
                val hasCin = traitsLower.any { it.contains("cinnamon") }
                return when {
                    hasBlue && hasYf && hasOpaline && traitsLower.any { it.contains("clearwing") } -> "Rainbow Budgie"
                    hasBlue && hasIno -> "Albino"
                    !hasBlue && hasIno -> "Lutino"
                    hasBlue && hasYf && hasOpaline -> "Yellowface Opaline Blue"
                    hasSpangle && hasOpaline -> "Opaline Spangle"
                    hasCin && hasOpaline -> "Cinnamon Opaline"
                    hasBlue && hasYf -> "Yellowface Sky Blue"
                    visualTraits.isEmpty() || traitsLower.contains("normal") -> "Normal Green"
                    else -> visualTraits.joinToString(" ")
                }
            }

            // Green-Cheeked Conure Compound Varieties
            cleanSp.contains("conure") -> {
                val hasCin = traitsLower.any { it.contains("cinnamon") }
                val hasYs = traitsLower.any { it.contains("yellow-sided") || it.contains("opaline") }
                val hasTq = traitsLower.any { it.contains("turquoise") }
                val hasDil = traitsLower.any { it.contains("dilute") }
                return when {
                    hasTq && hasCin && hasYs && hasDil -> "Mooncheek Conure"
                    hasCin && hasYs && hasDil -> "Suncheek Conure"
                    hasTq && hasCin && hasYs -> "Turquoise Pineapple"
                    hasCin && hasYs -> "Pineapple Conure"
                    hasTq && hasDil -> "Mint Conure"
                    hasTq && hasCin -> "Turquoise Cinnamon"
                    hasTq && hasYs -> "Turquoise Yellow-Sided"
                    visualTraits.isEmpty() || traitsLower.contains("normal") -> "Normal Green-Cheek"
                    else -> visualTraits.joinToString(" ")
                }
            }

            // Zebra Finch Compound Varieties
            cleanSp.contains("zebra") -> {
                val hasBc = traitsLower.any { it.contains("black cheek") }
                val hasBb = traitsLower.any { it.contains("black breast") }
                val hasOb = traitsLower.any { it.contains("orange breast") }
                val hasBf = traitsLower.any { it.contains("black face") }
                val hasFawn = traitsLower.any { it.contains("fawn") }
                val hasFf = traitsLower.any { it.contains("florida fancy") }
                val hasCfw = traitsLower.any { it.contains("chestnut flanked white") || it.contains("cfw") }
                val hasWhite = traitsLower.any { it.contains("white") } && !hasCfw
                return when {
                    hasOb && hasBb && hasBf -> "Orange Breast Black Face Black Breast (Triple Combo)"
                    hasOb && hasBb -> "Orange Breast Black Breast (OB/BB)"
                    hasBc && hasBb -> "Black Cheek Black Breast (BC/BB)"
                    hasBc && hasFawn -> "Fawn Black Cheek"
                    hasBb && hasFawn -> "Fawn Black Breast"
                    hasCfw && hasBc -> "CFW Black Cheek"
                    hasFf && hasOb -> "Florida Fancy Orange Breast"
                    hasWhite -> "Pure White"
                    visualTraits.isEmpty() || traitsLower.contains("normal") -> "Normal Grey"
                    else -> visualTraits.joinToString(" ")
                }
            }

            // Lovebird Compound Varieties
            cleanSp.contains("lovebird") || cleanSp.contains("fischer") || cleanSp.contains("masked") -> {
                val hasBlue = traitsLower.any { it.contains("blue") || it.contains("turquoise") }
                val hasIno = traitsLower.any { it.contains("ino") || it.contains("lutino") }
                val hasOp = traitsLower.any { it.contains("opaline") }
                val hasCin = traitsLower.any { it.contains("cinnamon") }
                return when {
                    hasBlue && hasIno -> "Creamino / White Ino"
                    !hasBlue && hasIno -> "Lutino"
                    hasBlue && hasOp -> "Opaline Turquoise"
                    hasOp && hasCin -> "Cinnamon Opaline"
                    hasBlue && traitsLower.any { it.contains("violet") } -> "Violet Turquoise"
                    visualTraits.isEmpty() || traitsLower.contains("normal") -> "Normal Green"
                    else -> visualTraits.joinToString(" ")
                }
            }

            // Gouldian Finch Compound Varieties
            cleanSp.contains("gouldian") -> {
                val head = when {
                    traitsLower.any { it.contains("red head") } -> "Red Head"
                    traitsLower.any { it.contains("black head") } -> "Black Head"
                    traitsLower.any { it.contains("yellow") && it.contains("head") } -> "Yellow Head"
                    else -> "Red Head"
                }
                val breast = when {
                    traitsLower.any { it.contains("white breast") } -> "White Breast"
                    traitsLower.any { it.contains("lilac breast") } -> "Lilac Breast"
                    else -> "Purple Breast"
                }
                val back = when {
                    traitsLower.any { it.contains("blue back") } -> "Blue Back"
                    traitsLower.any { it.contains("yellow back") || it.contains("pastel") } -> "Yellow/Pastel Back"
                    else -> "Green Back"
                }
                return "$head · $breast · $back"
            }

            else -> {
                return if (visualTraits.isEmpty() || traitsLower.contains("normal")) {
                    "Normal / Wild Type"
                } else {
                    visualTraits.joinToString(" ")
                }
            }
        }
    }

    /**
     * Extracts visual and split genetics from a Bird entity.
     * Enforces avian sex-linked carrier constraints for female birds (ZW hens cannot carry sex-linked splits).
     */
    fun extractGenetics(bird: Bird, isMale: Boolean = bird.gender.equals("Male", ignoreCase = true)): ParentGenetics {
        val vis = bird.mutation.split(",", "/", ";", "+")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("Normal", ignoreCase = true) && !it.equals("Wild Type", ignoreCase = true) }

        val spl = (bird.splitFor.ifBlank { bird.customFields["Split for"].orEmpty() })
            .split(",", "/", ";", "+")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val cleanSpl = if (!isMale) {
            val geneRepo = genesForSpecies(bird.speciesName)
            spl.filter { s ->
                val match = geneRepo.firstOrNull { it.name.equals(s, ignoreCase = true) || it.id.equals(s, ignoreCase = true) }
                match?.inheritance != InheritanceType.SEX_LINKED_RECESSIVE
            }
        } else {
            spl
        }

        return ParentGenetics(
            visualGenes = vis,
            splitGenes = cleanSpl
        )
    }
}
