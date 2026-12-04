package com.ngstudio.landrush.paperclash.io3d.game

/** How a theme's object surface is shaded. */
enum class Material { PAPER, CANDY, FELT, CLAY, PEARL, GLOW, ICE, GLOSS, MARBLE, ROCK, WOOD, GOLD }

/** Floating decoration drawn in the sky behind the object. */
enum class SkyDecor { CLOUDS, BUBBLES, LEAVES, DUST, RISING, STARS, SNOW, BEAMS, NONE, NEBULA, SPARKS, GLINTS }

/**
 * A playground look the player can buy in the store and equip: the sky gradient and its floating
 * decor, the object's material and colour, the light tint and how glossy paint looks.
 */
class Theme(
    val id: String,
    val name: String,
    val price: Int,
    val skyTop: Int,
    val skyBottom: Int,
    val decor: SkyDecor,
    val decorColor: Int,
    val material: Material,
    /** Object colour (lit side) and its shadow tint. */
    val base: Int,
    val shadow: Int,
    val light: Int,
    val gloss: Float,
    /** Colour used for store cards and small UI accents. */
    val accent: Int,
    val blurb: String,
)

object Themes {
    private fun c(hex: Long) = hex.toInt()

    /** Store id of "follow the world": each world uses its own theme. */
    const val AUTO = "auto"

    val all: List<Theme> = listOf(
        Theme("craft", "Craft Sky", 0, c(0xFF7CC8F2), c(0xFFDDF3FF), SkyDecor.CLOUDS, c(0xFFFFFFFF), Material.PAPER,
            c(0xFFFFFBF2), c(0xFFC9D3E8), c(0xFFFFF6E8), 0.35f, c(0xFF4BA3FF), "Cream paper toys in a blue sky."),
        Theme("bubblegum", "Bubblegum", 600, c(0xFFFF9CCB), c(0xFFFFE3F1), SkyDecor.BUBBLES, c(0xFFFFFFFF), Material.CANDY,
            c(0xFFFFE6F2), c(0xFFE7A9C9), c(0xFFFFF0F7), 0.7f, c(0xFFFF6FAE), "Glossy candy over a pink fizz."),
        Theme("mint", "Mint Garden", 800, c(0xFF8FD9B0), c(0xFFE8FFF1), SkyDecor.LEAVES, c(0xFF5FBF7F), Material.FELT,
            c(0xFFEFFAF1), c(0xFFB5D8BE), c(0xFFFFFFF0), 0.25f, c(0xFF39B26B), "Soft felt and floating leaves."),
        Theme("clay", "Sunset Clay", 1000, c(0xFFFF9A6B), c(0xFF8E6FD8), SkyDecor.DUST, c(0xFFFFE2C8), Material.CLAY,
            c(0xFFF5C9A7), c(0xFFB27C68), c(0xFFFFE7CF), 0.3f, c(0xFFE8744A), "Terracotta in a warm violet dusk."),
        Theme("sea", "Deep Sea", 1200, c(0xFF1C6FB8), c(0xFF65D3E8), SkyDecor.RISING, c(0xFFBFF4FF), Material.PEARL,
            c(0xFFF1F5FF), c(0xFF9DB6D8), c(0xFFE6FBFF), 0.6f, c(0xFF2A8BD6), "Pearl shapes under rising bubbles."),
        Theme("night", "Night Lights", 1500, c(0xFF141A3F), c(0xFF3A2F7A), SkyDecor.STARS, c(0xFFFFF4C2), Material.GLOW,
            c(0xFF2C3570), c(0xFF151A3C), c(0xFFB8C6FF), 0.8f, c(0xFF7B6CFF), "Navy toys with glowing paint."),
        Theme("snow", "Snow Globe", 1500, c(0xFFAFC9E8), c(0xFFF3F8FF), SkyDecor.SNOW, c(0xFFFFFFFF), Material.ICE,
            c(0xFFEAF6FF), c(0xFFA7C2DD), c(0xFFF3FBFF), 0.75f, c(0xFF6FB6E8), "Icy shapes and falling snow."),
        Theme("lemonade", "Lemonade", 1800, c(0xFFFFD24A), c(0xFFFFF6CF), SkyDecor.BEAMS, c(0xFFFFFFFF), Material.GLOSS,
            c(0xFFFFF4B8), c(0xFFE0C46A), c(0xFFFFFBE6), 0.65f, c(0xFFF5B800), "Sunny gloss and sunbeams."),
        Theme("marble", "Marble Gallery", 2000, c(0xFFC9CCD6), c(0xFFF4F4F6), SkyDecor.NONE, c(0xFFFFFFFF), Material.MARBLE,
            c(0xFFFBFBFC), c(0xFFBFC3CE), c(0xFFFFFFFF), 0.5f, c(0xFF8E96AA), "Veined marble in a quiet gallery."),
        Theme("galaxy", "Galaxy", 2500, c(0xFF2A1458), c(0xFF6C2E8F), SkyDecor.NEBULA, c(0xFFFF9CF0), Material.ROCK,
            c(0xFFD9D3E8), c(0xFF6E6487), c(0xFFF0E6FF), 0.45f, c(0xFFB36CFF), "Moon rock in a purple nebula."),
        Theme("wood", "Woodshop", 2500, c(0xFF8A5A3B), c(0xFFF0C891), SkyDecor.SPARKS, c(0xFFFFD08A), Material.WOOD,
            c(0xFFE7BE8E), c(0xFF9E6E47), c(0xFFFFE9C9), 0.35f, c(0xFFC07A3E), "Warm wood under shop lights."),
        Theme("gold", "Golden Hour", 4000, c(0xFFFF8A3D), c(0xFFFFE08A), SkyDecor.GLINTS, c(0xFFFFF3B0), Material.GOLD,
            c(0xFFFFD36B), c(0xFFB0782A), c(0xFFFFF1D0), 0.9f, c(0xFFFFB020), "Shining gold at sunset."),
    )

    private val byId = all.associateBy { it.id }

    fun byId(id: String): Theme = byId[id] ?: all[0]

    /** The theme for a level: the equipped one, or the world's own when Auto is equipped. */
    fun forLevel(equipped: String, world: Int): Theme =
        if (equipped == AUTO) all[(world - 1).coerceAtLeast(0) % all.size] else byId(equipped)
}
