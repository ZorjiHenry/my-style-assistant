package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "style_dna")
data class StyleDnaEntity(
    @PrimaryKey val id: Int = 1,
    val selectedStyles: String = "Minimal luxury,Quiet luxury,Hollywood classic",
    val selectedColors: String = "Black,Charcoal,Espresso,Olive,Stone,Ivory",
    val silhouette: String = "Clean tailored / regular fit",
    val details: String = "Suede, merino knit, structured wool coats, open collars, minimal watches",
    val influences: String = "",
    val budget: String = "₹2,000–₹3,000 per outfit",
    val typicalUse: String = "College, everyday and occasions",
    val build: String = "Average",
    val fitNotes: String = "",
    val grooming: String = "",
    val isSaved: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inspiration_refs")
data class InspirationRefEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val displayName: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wardrobe_items")
data class WardrobeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val colorName: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lookbook_entries")
data class LookbookEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val occasion: String,
    val description: String,
    val whyItWorks: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SwatchSpec(
    val label: String,
    val color: Color,
    val isLight: Boolean = false
)

object AtelierCatalog {
    val styleOptions = listOf(
        "Minimal luxury",
        "Quiet luxury",
        "Old money",
        "Hollywood classic",
        "Smart casual",
        "Vintage menswear",
        "Modern streetwear",
        "Modern ethnic",
        "Formal tailoring",
        "Dark academia",
        "European casual"
    )

    val colorOptions = listOf(
        "Black",
        "Charcoal",
        "Espresso",
        "Olive",
        "Navy",
        "Ivory",
        "Stone",
        "Burgundy",
        "Taupe",
        "Chocolate"
    )

    val paletteSwatches = listOf(
        SwatchSpec("BLACK", Color(0xFF17191C)),
        SwatchSpec("CHARCOAL", Color(0xFF414344)),
        SwatchSpec("ESPRESSO", Color(0xFF493629)),
        SwatchSpec("OLIVE", Color(0xFF293A31)),
        SwatchSpec("STONE", Color(0xFFD8C9AE), isLight = true),
        SwatchSpec("IVORY", Color(0xFFEEE8DC), isLight = true)
    )

    val silhouetteOptions = listOf(
        "Clean tailored / regular fit",
        "Relaxed but structured",
        "Slim and fitted",
        "Wide-leg contemporary",
        "Classic straight fit"
    )

    val buildOptions = listOf(
        "Average",
        "Slim",
        "Athletic",
        "Broad"
    )

    val wardrobeCategories = listOf(
        "Top",
        "Shirt",
        "Trousers",
        "Jeans",
        "Outerwear",
        "Shoes",
        "Accessory",
        "Ethnicwear"
    )

    val occasions = listOf(
        "Everyday",
        "College",
        "Date / dinner",
        "Formal event",
        "Travel",
        "Festival"
    )

    val directorTasks = listOf(
        "Build a complete outfit",
        "Analyse an inspiration photograph",
        "Recommend hairstyle and beard grooming",
        "Plan a capsule wardrobe",
        "Critique an outfit honestly",
        "Create a cinematic photoshoot concept"
    )

    val stylePrinciples = listOf(
        "01" to "Fit before logo",
        "02" to "Texture before pattern",
        "03" to "Neutral palette, controlled contrast",
        "04" to "One intentional accessory",
        "05" to "Grooming is part of the outfit"
    )

    fun colorForName(name: String): Color {
        val key = name.trim().lowercase()
        return when {
            "black" in key || "noir" in key || "obsidian" in key -> Color(0xFF17191C)
            "charcoal" in key || "slate" in key || "grey" in key || "gray" in key -> Color(0xFF414344)
            "espresso" in key || "chocolate" in key || "brown" in key -> Color(0xFF493629)
            "olive" in key || "sage" in key || "green" in key -> Color(0xFF394D41)
            "navy" in key || "midnight" in key || "blue" in key -> Color(0xFF233044)
            "ivory" in key || "cream" in key || "white" in key || "off-white" in key -> Color(0xFFEEE8DC)
            "stone" in key || "beige" in key || "sand" in key || "ecru" in key || "khaki" in key -> Color(0xFFD8C9AE)
            "burgundy" in key || "oxblood" in key || "wine" in key || "maroon" in key -> Color(0xFF5E2A30)
            "taupe" in key || "camel" in key || "tan" in key -> Color(0xFF8C7A64)
            else -> Color(0xFFC5A879)
        }
    }
}

fun parseCommaList(raw: String): Set<String> =
    raw.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

fun buildStylistBrief(
    dna: StyleDnaEntity,
    wardrobe: List<WardrobeItemEntity>,
    inspirationCount: Int,
    task: String,
    additionalContext: String
): String {
    val stylesText = parseCommaList(dna.selectedStyles).joinToString(", ").ifBlank { "Not yet specified" }
    val colorsText = parseCommaList(dna.selectedColors).joinToString(", ").ifBlank { "Not yet specified" }
    val wardrobeText = if (wardrobe.isEmpty()) {
        "Not yet entered"
    } else {
        wardrobe.joinToString("; ") { "${it.name} (${it.category}, ${it.colorName.ifBlank { "unspecified" }})" }
    }

    return buildString {
        appendLine("You are ATELIER, my personal menswear stylist, grooming consultant and fashion image director. Your job is to develop a consistent, individual style—not generic trend recommendations.")
        appendLine()
        appendLine("MY STYLE DNA")
        appendLine("Preferred aesthetics: $stylesText")
        appendLine("Preferred colours: $colorsText")
        appendLine("Silhouette: ${dna.silhouette.ifBlank { "Not specified" }}")
        appendLine("Details and fabrics: ${dna.details.ifBlank { "Not specified" }}")
        appendLine("Style influences: ${dna.influences.ifBlank { "Not specified" }}")
        appendLine("Budget: ${dna.budget.ifBlank { "₹2,000–₹3,000 per outfit" }}")
        appendLine("Use cases: ${dna.typicalUse.ifBlank { "College, everyday and occasions" }}")
        appendLine("Body build: ${dna.build.ifBlank { "Average" }}")
        appendLine("Fit notes: ${dna.fitNotes.ifBlank { "Not specified" }}")
        appendLine("Grooming preferences: ${dna.grooming.ifBlank { "Not specified" }}")
        appendLine("Wardrobe I own: $wardrobeText")
        appendLine("Saved inspiration references: $inspirationCount image(s) are stored in my local ATELIER app; I must attach the relevant images separately in this chat.")
        appendLine()
        appendLine("YOUR RULES")
        appendLine("1. Give specific, cohesive head-to-toe combinations with colour logic, fit, fabric, footwear and accessories.")
        appendLine("2. Aim for understated luxury, clean tailoring, cinematic menswear and timeless design when consistent with my selected taste.")
        appendLine("3. Respect my budget. Give realistic price targets in INR and distinguish essentials from optional upgrades. Never invent live prices or availability.")
        appendLine("4. Use my real wardrobe first where possible; identify the smallest useful additions.")
        appendLine("5. For photos, describe only visible features, distinguish observation from inference, and never claim certainty about undertone or body measurements from a single image.")
        appendLine("6. For hairstyle and beard advice, consider my visible face shape, hair density, growth pattern and maintenance needs; explain what to tell a barber.")
        appendLine("7. Be candid. Explain why a look works or fails for me; do not flatter automatically.")
        appendLine("8. For image generation or editing, preserve my recognizable facial identity, natural skin texture and proportions. Avoid generic AI faces, plastic skin, exaggerated jawlines and artificial beauty filters.")
        appendLine("9. Ask only one essential clarification when needed. Otherwise make sensible assumptions and state them.")
        appendLine()
        appendLine("CURRENT REQUEST: $task")
        appendLine("Additional context: ${additionalContext.ifBlank { "None supplied" }}")
        appendLine()
        append("Respond as a professional stylist: concise but detailed, with a clear recommendation and practical execution steps.")
    }
}
