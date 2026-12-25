package com.example.data

import kotlinx.coroutines.delay

/**
 * Abstraction for ATELIER's AI Style Director consultation engine.
 * Currently backed by [PlaceholderAiStyleRepository] because Firebase setup was declined.
 * Can be swapped to Firebase AI Logic (`Firebase.ai`) once Firebase is enabled.
 */
interface AiStyleRepository {
    val isLiveModelConnected: Boolean

    suspend fun consultStylist(
        task: String,
        context: String,
        dna: StyleDnaEntity,
        wardrobe: List<WardrobeItemEntity>,
        inspirationCount: Int,
        hasAttachedPhoto: Boolean
    ): AiConsultationResult
}

data class AiConsultationResult(
    val title: String,
    val task: String,
    val body: String,
    val isPlaceholder: Boolean
)

class PlaceholderAiStyleRepository : AiStyleRepository {
    override val isLiveModelConnected: Boolean = false

    override suspend fun consultStylist(
        task: String,
        context: String,
        dna: StyleDnaEntity,
        wardrobe: List<WardrobeItemEntity>,
        inspirationCount: Int,
        hasAttachedPhoto: Boolean
    ): AiConsultationResult {
        delay(350)
        val styles = parseCommaList(dna.selectedStyles).take(3).joinToString(" · ").ifBlank { "Minimal luxury" }
        val colors = parseCommaList(dna.selectedColors).take(4).joinToString(", ").ifBlank { "Black, Charcoal, Stone, Ivory" }
        val ownedNote = if (wardrobe.isNotEmpty()) {
            "Drawing from your saved pieces (${wardrobe.take(3).joinToString { it.name }})."
        } else {
            "Add pieces in Wardrobe so future consultations prioritize what you already own."
        }
        val photoNote = if (hasAttachedPhoto) {
            "\n\nNote on your attached photo: Live image inspection requires Gemini via Firebase AI Logic. Copy the Operating Brief below and attach the image in a live assistant for pixel-level critique."
        } else {
            ""
        }

        val sampleBody = when (task) {
            "Build a complete outfit" -> """
                [SAMPLE RESPONSE — Placeholder Mode]

                Direction: $styles
                Core palette: $colors
                Target budget: ${dna.budget.ifBlank { "₹2,000–₹3,000" }}

                • Top: Heavyweight textured knit polo or crisp relaxed poplin shirt in ivory or stone — open collar for quiet confidence.
                • Trousers: Straight-fit charcoal or espresso pleated trousers (${dna.silhouette.ifBlank { "Clean tailored / regular fit" }}), minimal break.
                • Footwear: Matte black or espresso leather loafers / low-profile suede sneakers with zero contrast logos.
                • Accessory: One restrained brushed-steel or leather-strap dress watch.

                Wardrobe anchor: $ownedNote
                ${if (context.isNotBlank()) "\nTailored note for \"$context\": Adjust layering weight by swapping the knit for breathable cotton-linen or adding a structured overshirt." else ""}$photoNote
            """.trimIndent()

            "Recommend hairstyle and beard grooming" -> """
                [SAMPLE RESPONSE — Placeholder Mode]

                Grooming direction aligned with $styles:
                • Hair: Ask your barber for a tapered scissor cut preserving natural top length for a softly swept side part or matte textured flow — avoid harsh razor skin fades.
                • Beard: Keep a balanced 3–4mm boxed stubble with a natural cheek line and crisp neckline two fingers above the Adam's apple.
                • Finish: Light matte clay for texture without wet shine.
                ${if (dna.grooming.isNotBlank()) "\nYour noted preference: \"${dna.grooming}\"" else ""}$photoNote
            """.trimIndent()

            "Plan a capsule wardrobe" -> """
                [SAMPLE RESPONSE — Placeholder Mode]

                10-Piece Core Capsule ($colors):
                1. Charcoal straight-fit trousers (foundation)
                2. Black pleated or tailored chinos
                3. Stone or ecru crisp cotton shirt
                4. Ivory heavyweight crewneck tee
                5. Espresso merino or textured knit polo
                6. Olive structured overshirt / chore jacket
                7. Matte black leather belt (minimal buckle)
                8. Espresso suede or dark leather loafers
                9. Minimal leather-strap watch
                10. Tailored dark neutral outerwear piece

                $ownedNote$photoNote
            """.trimIndent()

            else -> """
                [SAMPLE RESPONSE — Placeholder Mode]

                Task: $task
                Aesthetic lens: $styles
                Saved references considered: $inspirationCount

                1. Start with silhouette harmony (${dna.silhouette.ifBlank { "clean tailored" }}) before worrying about color pops.
                2. Keep contrast controlled across $colors; let fabric weight and weave carry visual interest.
                3. Pair with one deliberate accessory and clean grooming so the look feels effortless rather than styled.

                $ownedNote
                For live personalized analysis or photo critique, copy the generated Operating Brief below — or enable Firebase AI Logic to connect Gemini directly inside Atelier.$photoNote
            """.trimIndent()
        }

        return AiConsultationResult(
            title = "Sample Consultation",
            task = task,
            body = sampleBody,
            isPlaceholder = true
        )
    }
}
