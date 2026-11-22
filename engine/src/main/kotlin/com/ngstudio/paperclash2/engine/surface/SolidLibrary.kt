package com.ngstudio.paperclash2.engine.surface

import com.ngstudio.paperclash2.engine.surface.Sdf.capsule
import com.ngstudio.paperclash2.engine.surface.Sdf.ellipsoid
import com.ngstudio.paperclash2.engine.surface.Sdf.roundBox
import com.ngstudio.paperclash2.engine.surface.Sdf.roundCone
import com.ngstudio.paperclash2.engine.surface.Sdf.roundCyl
import com.ngstudio.paperclash2.engine.surface.Sdf.smooth
import com.ngstudio.paperclash2.engine.surface.Sdf.sphere
import com.ngstudio.paperclash2.engine.surface.Sdf.spike
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Every playable 3D object, in album order. All are original designs. */
object SolidLibrary {
    private const val INK = 0xFF26263A.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val ORANGE = 0xFFFF9A2E.toInt()
    private const val BROWN = 0xFF7A4B2A.toInt()
    private const val LEAF = 0xFF4CB050.toInt()
    private const val RED = 0xFFE8344A.toInt()
    private const val PINK = 0xFFFF7FA0.toInt()
    private const val GOLD = 0xFFFFC23D.toInt()
    private const val SKYBLUE = 0xFF6CC8FF.toInt()
    private const val LAVENDER = 0xFFB8A6FF.toInt()
    private const val NEUTRAL = 0xFFFFFFFF.toInt()

    private fun eyes(x: Float, y: Float, z: Float, size: Float) =
        listOf(Decor(DecorKind.EYE, x, y, z, size, INK), Decor(DecorKind.EYE, -x, y, z, size, INK))

    private fun translate(s: Sdf3, tx: Float, ty: Float, tz: Float) = Sdf3 { x, y, z -> s.d(x - tx, y - ty, z - tz) }

    val all: List<SolidDef> = listOf(
        // ------------------------------------------------------------------ basics
        SolidDef("sphere", "Bubble", SolidCategory.BASICS, 0, false, NEUTRAL, sphere(1f)),
        SolidDef("cube", "Puff Cube", SolidCategory.BASICS, 0, false, NEUTRAL, roundBox(0.78f, 0.78f, 0.78f, 0.34f)),
        SolidDef(
            "dice", "Lucky Dice", SolidCategory.BASICS, 0, false, NEUTRAL, roundBox(0.74f, 0.74f, 0.74f, 0.22f),
            listOf(
                Decor(DecorKind.PIP, 0f, 0f, 1f, 0.12f, INK),
                Decor(DecorKind.PIP, 1f, 0.38f, 0.38f, 0.11f, INK), Decor(DecorKind.PIP, 1f, -0.38f, -0.38f, 0.11f, INK),
                Decor(DecorKind.PIP, 0.4f, 1f, 0.4f, 0.1f, INK), Decor(DecorKind.PIP, 0f, 1f, 0f, 0.1f, INK), Decor(DecorKind.PIP, -0.4f, 1f, -0.4f, 0.1f, INK),
                Decor(DecorKind.PIP, 0.38f, -1f, 0.38f, 0.1f, INK), Decor(DecorKind.PIP, -0.38f, -1f, 0.38f, 0.1f, INK),
                Decor(DecorKind.PIP, 0.38f, -1f, -0.38f, 0.1f, INK), Decor(DecorKind.PIP, -0.38f, -1f, -0.38f, 0.1f, INK),
            ),
        ),
        SolidDef("pill", "Capsule", SolidCategory.BASICS, 1, false, 0xFFE6F2FF.toInt(), capsule(-0.55f, 0f, 0f, 0.55f, 0f, 0f, 0.6f)),
        SolidDef("egg", "Egg", SolidCategory.BASICS, 0, true, 0xFFFFF6E6.toInt(), smooth(0.5f, sphere(0.8f, 0f, -0.15f, 0f), sphere(0.56f, 0f, 0.45f, 0f))),
        SolidDef("gem", "Gem", SolidCategory.BASICS, 1, false, 0xFFE8F4FF.toInt(), Sdf.octahedron(1.15f, 0.16f)),
        SolidDef("drum", "Cushion", SolidCategory.BASICS, 1, false, NEUTRAL, roundCyl(1.0f, 0.52f, 0.42f)),
        SolidDef("gumdrop", "Gumdrop", SolidCategory.BASICS, 1, true, 0xFFFFE8F4.toInt(), roundCone(0.85f, 0.3f, 1.05f, y0 = -0.55f)),
        SolidDef("peanut", "Peanut", SolidCategory.BASICS, 1, false, 0xFFFFF1DC.toInt(), smooth(0.38f, sphere(0.64f, -0.45f, 0f, 0f), sphere(0.6f, 0.5f, 0f, 0f))),
        SolidDef("star", "Puffy Star", SolidCategory.BASICS, 2, false, 0xFFFFF7D6.toInt(), Sdf.puff(Sdf.star2(5, 0.5f, 1.08f), 0.38f, 0.3f)),
        SolidDef("heart", "Puffy Heart", SolidCategory.BASICS, 1, true, 0xFFFFE6EE.toInt(), Sdf.puff(Sdf.heart2(), 0.4f, 0.3f)),

        // ------------------------------------------------------------------ treats
        SolidDef(
            "apple", "Apple", SolidCategory.TREATS, 0, true, 0xFFFFE3E3.toInt(),
            Sdf.carve(sphere(0.95f), 0.25f, sphere(0.32f, 0f, 1.02f, 0f), sphere(0.25f, 0f, -1.0f, 0f)),
            listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, BROWN, 0.38f), Decor(DecorKind.BALL, 0.25f, 1f, 0.08f, 0.12f, LEAF, 0.18f)),
        ),
        SolidDef(
            "pumpkin", "Pumpkin", SolidCategory.TREATS, 1, true, 0xFFFFE7CC.toInt(),
            Sdf.bumps(ellipsoid(1.0f, 0.78f, 1.0f), 0.07f, Sdf.lobes(8)),
            listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.09f, 0xFF5C7A2E.toInt(), 0.32f)),
        ),
        SolidDef(
            "cupcake", "Cupcake", SolidCategory.TREATS, 1, true, 0xFFFFEAF2.toInt(),
            smooth(0.2f, roundCone(0.6f, 0.8f, 0.7f, y0 = -0.9f), ellipsoid(0.86f, 0.55f, 0.86f, 0f, 0.05f, 0f), sphere(0.46f, 0f, 0.45f, 0f)),
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.17f, RED, 0.06f)),
        ),
        SolidDef(
            "mushroom", "Mushroom", SolidCategory.TREATS, 2, true, 0xFFFFE6E0.toInt(),
            smooth(0.15f, ellipsoid(1.05f, 0.62f, 1.05f, 0f, 0.3f, 0f), roundCyl(0.42f, 0.55f, 0.15f, 0f, -0.45f, 0f)),
            listOf(
                Decor(DecorKind.PIP, 0.5f, 0.8f, 0.3f, 0.14f, WHITE), Decor(DecorKind.PIP, -0.6f, 0.7f, 0.2f, 0.13f, WHITE),
                Decor(DecorKind.PIP, 0.1f, 0.85f, -0.6f, 0.15f, WHITE), Decor(DecorKind.PIP, 0.2f, 0.9f, 0.62f, 0.12f, WHITE),
                Decor(DecorKind.PIP, -0.3f, 1f, -0.1f, 0.1f, WHITE),
            ),
        ),
        SolidDef(
            "lemon", "Lemon", SolidCategory.TREATS, 1, false, 0xFFFFF8CC.toInt(),
            smooth(0.3f, ellipsoid(0.78f, 0.78f, 1.0f), sphere(0.2f, 0f, 0f, 1.02f), sphere(0.2f, 0f, 0f, -1.02f)),
        ),
        SolidDef(
            "berry", "Berry", SolidCategory.TREATS, 1, true, 0xFFFFDADA.toInt(),
            smooth(0.45f, sphere(0.76f, 0f, 0.22f, 0f), sphere(0.36f, 0f, -0.62f, 0f)),
            listOf(
                Decor(DecorKind.CONE, 0.35f, 1f, 0f, 0.07f, LEAF, 0.3f), Decor(DecorKind.CONE, -0.2f, 1f, 0.3f, 0.07f, LEAF, 0.3f),
                Decor(DecorKind.CONE, -0.2f, 1f, -0.3f, 0.07f, LEAF, 0.3f),
            ),
        ),
        SolidDef("onigiri", "Rice Ball", SolidCategory.TREATS, 1, true, NEUTRAL, Sdf.puff(Sdf.triangle2(1.05f, 0.38f), 0.44f, 0.34f)),
        SolidDef(
            "cookie", "Cookie", SolidCategory.TREATS, 1, false, 0xFFFFE9C9.toInt(), roundCyl(1.02f, 0.32f, 0.3f),
            listOf(
                Decor(DecorKind.PIP, 0.4f, 1f, 0.2f, 0.11f, BROWN), Decor(DecorKind.PIP, -0.3f, 1f, 0.45f, 0.1f, BROWN),
                Decor(DecorKind.PIP, 0.1f, 1f, -0.5f, 0.1f, BROWN), Decor(DecorKind.PIP, -0.5f, 1f, -0.25f, 0.09f, BROWN),
                Decor(DecorKind.PIP, 0.35f, -1f, -0.3f, 0.1f, BROWN), Decor(DecorKind.PIP, -0.35f, -1f, 0.2f, 0.1f, BROWN),
            ),
        ),
        SolidDef("melon", "Melon", SolidCategory.TREATS, 0, false, 0xFFE3F5D8.toInt(), ellipsoid(1.05f, 0.86f, 0.86f)),
        SolidDef(
            "candy", "Candy", SolidCategory.TREATS, 2, false, 0xFFFFE6F6.toInt(),
            smooth(0.16f, sphere(0.68f), spike(0.55f, 0f, 0f, 1.15f, 0f, 0f, 0.14f, 0.42f), spike(-0.55f, 0f, 0f, -1.15f, 0f, 0f, 0.14f, 0.42f)),
        ),

        // ------------------------------------------------------------------ animals
        SolidDef(
            "duck", "Duck", SolidCategory.ANIMALS, 1, true, 0xFFFFF4C2.toInt(),
            smooth(0.25f, ellipsoid(0.72f, 0.6f, 0.95f, 0f, -0.2f, -0.05f), sphere(0.46f, 0f, 0.5f, 0.42f), spike(0f, -0.05f, -0.8f, 0f, 0.28f, -1.12f, 0.28f, 0.1f)),
            listOf(Decor(DecorKind.CONE, 0f, 0.55f, 0.95f, 0.13f, ORANGE, 0.32f)) + eyes(0.2f, 0.7f, 0.8f, 0.075f),
        ),
        SolidDef(
            "cat", "Kitty", SolidCategory.ANIMALS, 1, true, NEUTRAL,
            smooth(0.12f, sphere(0.9f), spike(0.48f, 0.6f, 0f, 0.62f, 1.18f, 0f, 0.32f, 0.06f), spike(-0.48f, 0.6f, 0f, -0.62f, 1.18f, 0f, 0.32f, 0.06f)),
            eyes(0.33f, 0.25f, 0.9f, 0.1f) + Decor(DecorKind.BALL, 0f, 0.02f, 1f, 0.07f, PINK, 0.02f),
        ),
        SolidDef(
            "bear", "Teddy", SolidCategory.ANIMALS, 1, true, 0xFFFFEEDD.toInt(),
            smooth(0.15f, sphere(0.9f), sphere(0.32f, 0.62f, 0.7f, 0f), sphere(0.32f, -0.62f, 0.7f, 0f), sphere(0.36f, 0f, -0.2f, 0.72f)),
            eyes(0.3f, 0.25f, 0.9f, 0.09f) + Decor(DecorKind.BALL, 0f, -0.08f, 1f, 0.1f, INK, 0.02f),
        ),
        SolidDef(
            "pig", "Piggy", SolidCategory.ANIMALS, 1, true, 0xFFFFDDE5.toInt(),
            smooth(0.15f, ellipsoid(0.95f, 0.85f, 0.9f), capsule(0f, -0.05f, 0.72f, 0f, -0.05f, 1.0f, 0.3f),
                spike(0.45f, 0.6f, 0f, 0.6f, 1.05f, 0.1f, 0.25f, 0.06f), spike(-0.45f, 0.6f, 0f, -0.6f, 1.05f, 0.1f, 0.25f, 0.06f)),
            eyes(0.35f, 0.35f, 0.85f, 0.08f) + listOf(
                Decor(DecorKind.PIP, 0.1f, -0.05f, 1f, 0.06f, 0xFFB05070.toInt()), Decor(DecorKind.PIP, -0.1f, -0.05f, 1f, 0.06f, 0xFFB05070.toInt()),
            ),
        ),
        SolidDef(
            "owl", "Owl", SolidCategory.ANIMALS, 1, true, 0xFFF3E8FF.toInt(),
            smooth(0.18f, sphere(0.85f, 0f, -0.1f, 0f), sphere(0.6f, 0f, 0.45f, 0f),
                spike(0.4f, 0.85f, 0f, 0.55f, 1.28f, 0f, 0.2f, 0.05f), spike(-0.4f, 0.85f, 0f, -0.55f, 1.28f, 0f, 0.2f, 0.05f)),
            eyes(0.28f, 0.42f, 0.9f, 0.17f) + Decor(DecorKind.CONE, 0f, 0.25f, 1f, 0.08f, ORANGE, 0.2f),
        ),
        SolidDef(
            "chick", "Chick", SolidCategory.ANIMALS, 0, true, 0xFFFFF6C4.toInt(),
            smooth(0.3f, sphere(0.85f, 0f, -0.15f, 0f), sphere(0.5f, 0f, 0.65f, 0.15f)),
            eyes(0.18f, 0.75f, 0.62f, 0.07f) + Decor(DecorKind.CONE, 0f, 0.6f, 1f, 0.08f, ORANGE, 0.2f),
        ),
        SolidDef(
            "fish", "Fish", SolidCategory.ANIMALS, 2, true, 0xFFE0F0FF.toInt(),
            smooth(0.22f, ellipsoid(0.55f, 0.78f, 1.0f), spike(0f, 0f, -0.85f, 0f, 0f, -1.32f, 0.3f, 0.55f)),
            eyes(0.36f, 0.25f, 0.62f, 0.09f),
        ),
        SolidDef(
            "whale", "Whale", SolidCategory.ANIMALS, 2, true, 0xFFDDEBFF.toInt(),
            smooth(0.3f, ellipsoid(0.86f, 0.7f, 1.15f, 0f, 0f, 0.1f), spike(0f, 0.05f, -0.9f, 0f, 0.38f, -1.36f, 0.3f, 0.12f)),
            eyes(0.62f, -0.05f, 0.58f, 0.08f),
        ),
        SolidDef(
            "turtle", "Turtle", SolidCategory.ANIMALS, 2, true, 0xFFE4F5DA.toInt(),
            smooth(0.15f, ellipsoid(0.95f, 0.6f, 1.0f, 0f, 0.05f, 0f), sphere(0.32f, 0f, 0f, 1.05f),
                sphere(0.25f, 0.65f, -0.25f, 0.6f), sphere(0.25f, -0.65f, -0.25f, 0.6f), sphere(0.25f, 0.65f, -0.25f, -0.6f), sphere(0.25f, -0.65f, -0.25f, -0.6f)),
            eyes(0.14f, 0.08f, 1f, 0.06f),
        ),
        SolidDef(
            "frog", "Froggy", SolidCategory.ANIMALS, 1, true, 0xFFE0F7D4.toInt(),
            smooth(0.2f, ellipsoid(1.0f, 0.7f, 0.85f), sphere(0.32f, 0.42f, 0.55f, 0.25f), sphere(0.32f, -0.42f, 0.55f, 0.25f)),
            eyes(0.45f, 0.78f, 0.45f, 0.13f),
        ),

        // ------------------------------------------------------------------ things
        SolidDef(
            "planet", "Ringed Planet", SolidCategory.THINGS, 0, false, 0xFFEDE6FF.toInt(), sphere(0.95f),
            listOf(Decor(DecorKind.RING, 0.25f, 1f, 0.15f, 0.2f, LAVENDER, 1.55f)),
        ),
        SolidDef(
            "cloud", "Cloud", SolidCategory.THINGS, 1, true, NEUTRAL,
            smooth(0.32f, sphere(0.6f, 0f, 0.1f, 0f), sphere(0.48f, 0.55f, -0.05f, 0f), sphere(0.48f, -0.55f, -0.05f, 0f),
                sphere(0.42f, 0.25f, 0.4f, 0.1f), sphere(0.42f, -0.3f, 0.35f, -0.1f), sphere(0.45f, 0f, 0f, 0.42f), sphere(0.45f, 0f, 0f, -0.42f)),
        ),
        SolidDef(
            "bell", "Bell", SolidCategory.THINGS, 1, true, 0xFFFFF0C8.toInt(),
            Sdf.lathe(-0.85f, 0.72f, 0.06f) { y -> 0.34f + 0.62f * ((0.72f - y) / 1.57f).coerceIn(0f, 1f).pow(1.5f) },
            listOf(Decor(DecorKind.BALL, 0f, -1f, 0f, 0.16f, GOLD, 0.05f), Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, GOLD, 0.06f)),
        ),
        SolidDef(
            "lantern", "Lantern", SolidCategory.THINGS, 1, true, 0xFFFFE0D8.toInt(),
            Sdf.bumps(roundCyl(0.82f, 0.85f, 0.46f), 0.05f, Sdf.lobes(10)),
            listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.14f, INK, 0.16f), Decor(DecorKind.CONE, 0f, -1f, 0f, 0.12f, GOLD, 0.2f)),
        ),
        SolidDef(
            "crown", "Crown", SolidCategory.THINGS, 2, true, 0xFFFFF1C2.toInt(),
            smooth(0.15f, roundCyl(0.85f, 0.5f, 0.24f), *Array(5) { k ->
                val a = k * 2.0 * PI / 5
                val cx = (cos(a) * 0.62).toFloat()
                val cz = (sin(a) * 0.62).toFloat()
                spike(cx, 0.35f, cz, cx * 1.05f, 1.02f, cz * 1.05f, 0.2f, 0.06f)
            }),
            List(5) { k ->
                val a = (k + 0.5) * 2.0 * PI / 5
                Decor(DecorKind.PIP, cos(a).toFloat(), 0f, sin(a).toFloat(), 0.1f, if (k % 2 == 0) RED else SKYBLUE)
            },
        ),
        SolidDef(
            "rocket", "Rocket", SolidCategory.THINGS, 2, true, NEUTRAL,
            smooth(0.18f, capsule(0f, -0.55f, 0f, 0f, 0.45f, 0f, 0.55f), spike(0f, 0.45f, 0f, 0f, 1.15f, 0f, 0.5f, 0.08f),
                spike(0.45f, -0.5f, 0f, 0.88f, -0.98f, 0f, 0.2f, 0.07f), spike(-0.45f, -0.5f, 0f, -0.88f, -0.98f, 0f, 0.2f, 0.07f),
                spike(0f, -0.5f, 0.45f, 0f, -0.98f, 0.88f, 0.2f, 0.07f), spike(0f, -0.5f, -0.45f, 0f, -0.98f, -0.88f, 0.2f, 0.07f)),
            listOf(Decor(DecorKind.BALL, 0f, 0.22f, 1f, 0.19f, SKYBLUE, 0.02f)),
        ),
        SolidDef(
            "robot", "Robot", SolidCategory.THINGS, 1, true, 0xFFEAF0F6.toInt(), roundBox(0.8f, 0.72f, 0.72f, 0.22f),
            eyes(0.3f, 0.15f, 1f, 0.13f) + listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.04f, INK, 0.42f), Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, RED, 0.45f)),
        ),
        SolidDef(
            "ufo", "Saucer", SolidCategory.THINGS, 2, true, 0xFFE8EEF8.toInt(),
            smooth(0.2f, roundCyl(1.06f, 0.22f, 0.2f), sphere(0.55f, 0f, 0.25f, 0f)),
            List(8) { k ->
                val a = k * 2.0 * PI / 8
                Decor(DecorKind.PIP, cos(a).toFloat(), 0f, sin(a).toFloat(), 0.08f, if (k % 2 == 0) GOLD else PINK)
            },
        ),
        SolidDef(
            "trophy", "Trophy", SolidCategory.THINGS, 2, true, 0xFFFFF1C2.toInt(),
            Sdf.lathe(-0.9f, 0.88f, 0.05f) { y ->
                when {
                    y < -0.6f -> 0.7f
                    y < -0.25f -> 0.4f + 0.3f * ((-0.25f - y) / 0.35f).pow(2f)
                    else -> 0.4f + 0.48f * ((y + 0.25f) / 1.13f).pow(0.6f)
                }
            },
        ),
        SolidDef(
            "cottage", "Cottage", SolidCategory.THINGS, 2, true, 0xFFFFF4E8.toInt(),
            smooth(0.12f, roundBox(0.72f, 0.5f, 0.62f, 0.16f, 0f, -0.32f, 0f), translate(Sdf.puff(Sdf.triangle2(0.98f, 0.16f), 0.64f, 0.16f), 0f, 0.38f, 0f)),
            listOf(Decor(DecorKind.PIP, 0f, -0.4f, 1f, 0.16f, BROWN)),
        ),

        // ------------------------------------------------------------------ sky
        SolidDef(
            "moon", "Moon", SolidCategory.SKY, 1, false, 0xFFF0F0FF.toInt(),
            Sdf.carve(sphere(0.95f), 0.08f, sphere(0.25f, 0.45f, 0.55f, 0.75f), sphere(0.2f, -0.6f, 0.2f, 0.8f), sphere(0.3f, 0.1f, -0.6f, 0.85f),
                sphere(0.22f, -0.5f, -0.4f, -0.8f), sphere(0.28f, 0.7f, -0.2f, -0.7f)),
        ),
        SolidDef(
            "sun", "Sunny", SolidCategory.SKY, 2, true, 0xFFFFF0B0.toInt(), Sdf.bumps(sphere(0.86f), 0.22f, Sdf.rays(4)),
            eyes(0.25f, 0.18f, 1f, 0.09f),
        ),
        SolidDef(
            "comet", "Comet", SolidCategory.SKY, 2, false, 0xFFE6F3FF.toInt(),
            smooth(0.3f, sphere(0.7f, 0f, 0f, 0.25f), spike(0f, 0f, 0.1f, 0f, 0f, -1.2f, 0.55f, 0.12f)),
        ),
        SolidDef(
            "snowman", "Snowman", SolidCategory.SKY, 1, true, NEUTRAL,
            smooth(0.2f, sphere(0.68f, 0f, -0.4f, 0f), sphere(0.5f, 0f, 0.45f, 0f)),
            eyes(0.16f, 0.62f, 0.85f, 0.06f) + Decor(DecorKind.CONE, 0f, 0.48f, 1f, 0.07f, ORANGE, 0.36f),
        ),
        SolidDef(
            "asteroid", "Asteroid", SolidCategory.SKY, 1, false, 0xFFEFE9E0.toInt(),
            Sdf.bumps(sphere(0.9f), 0.12f) { x, y, z -> sin(x * 3.1f + 0.5f) * sin(y * 4.3f) * sin(z * 5.2f + 1f) },
        ),
        SolidDef(
            "balloon", "Balloon", SolidCategory.SKY, 0, true, 0xFFFFE8EE.toInt(),
            smooth(0.2f, ellipsoid(0.82f, 0.98f, 0.82f, 0f, 0.12f, 0f), roundCone(0.13f, 0.24f, 0.3f, y0 = -1.0f)),
        ),
    )

    private val byId = all.associateBy { it.id }
    private val shapes = HashMap<String, SolidShape>()

    fun byId(id: String): SolidDef = byId[id] ?: all[0]

    fun has(id: String) = id in byId

    fun inCategory(c: SolidCategory) = all.filter { it.category == c }

    /** The sampled surface of an object (built once, shared by every level and thread). */
    fun shape(id: String): SolidShape {
        synchronized(shapes) { shapes[id]?.let { return it } }
        val s = SolidShape(byId(id))
        synchronized(shapes) { return shapes.getOrPut(id) { s } }
    }
}
