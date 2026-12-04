package com.ngstudio.landrush.paperclash.io3d.engine.surface

import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.capsule
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.ellipsoid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundBox
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundCone
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundCyl
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.smooth
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.sphere
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.spike
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Every playable 3D object, in album order. All are original designs. */
object SolidLibrary {
    internal const val INK = 0xFF26263A.toInt()
    internal const val WHITE = 0xFFFFFFFF.toInt()
    internal const val ORANGE = 0xFFFF9A2E.toInt()
    internal const val BROWN = 0xFF7A4B2A.toInt()
    internal const val LEAF = 0xFF4CB050.toInt()
    internal const val RED = 0xFFE8344A.toInt()
    internal const val PINK = 0xFFFF7FA0.toInt()
    internal const val GOLD = 0xFFFFC23D.toInt()
    internal const val SKYBLUE = 0xFF6CC8FF.toInt()
    internal const val LAVENDER = 0xFFB8A6FF.toInt()
    internal const val NEUTRAL = 0xFFFFFFFF.toInt()

    internal fun eyes(x: Float, y: Float, z: Float, size: Float) =
        listOf(Decor(DecorKind.EYE, x, y, z, size, INK), Decor(DecorKind.EYE, -x, y, z, size, INK))

    internal fun translate(s: Sdf3, tx: Float, ty: Float, tz: Float) = Sdf.translate(s, tx, ty, tz)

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
    ) + more() +
        SolidLibraryBasics.more() +
        SolidLibraryTreats.more() +
        SolidLibraryAnimals.more() +
        SolidLibraryThings.more() +
        SolidLibrarySky.more()

    /** The second 53 objects (the journey's 100). */
    private fun more(): List<SolidDef> = listOf(
        // ------------------------------------------------------------------ basics
        SolidDef("bean", "Jelly Bean", SolidCategory.BASICS, 1, false, 0xFFFFE4F0.toInt(),
            smooth(0.3f, sphere(0.55f, -0.45f, -0.1f, 0f), sphere(0.55f, 0.45f, -0.1f, 0f), sphere(0.5f, 0f, 0.15f, 0f))),
        SolidDef("pebble", "Pebble", SolidCategory.BASICS, 0, false, 0xFFF1EEE8.toInt(), ellipsoid(1.05f, 0.62f, 0.85f)),
        SolidDef("barrel", "Barrel", SolidCategory.BASICS, 1, true, 0xFFFFEBD6.toInt(),
            Sdf.lathe(-0.9f, 0.9f, 0.08f) { y -> 0.66f + 0.14f * (1f - y * y) }),
        SolidDef("hexpuff", "Hex Puff", SolidCategory.BASICS, 1, false, 0xFFE6F0FF.toInt(),
            Sdf.bumps(roundCyl(0.95f, 0.5f, 0.36f), 0.06f, Sdf.lobes(6))),
        SolidDef("tetra", "Pyramid Puff", SolidCategory.BASICS, 1, false, 0xFFFFF3D8.toInt(), Sdf.tetra(0.62f, 0.3f)),
        SolidDef("spinner", "Spinning Top", SolidCategory.BASICS, 2, true, 0xFFE8F6FF.toInt(),
            smooth(0.15f, spike(0f, -0.95f, 0f, 0f, -0.15f, 0f, 0.07f, 0.72f), ellipsoid(0.92f, 0.38f, 0.92f, 0f, -0.05f, 0f),
                capsule(0f, 0.2f, 0f, 0f, 0.78f, 0f, 0.14f))),
        SolidDef("button", "Button", SolidCategory.BASICS, 1, false, 0xFFFFE3E3.toInt(), roundCyl(1.0f, 0.3f, 0.24f),
            listOf(
                Decor(DecorKind.PIP, 0.28f, 1f, 0.28f, 0.1f, INK), Decor(DecorKind.PIP, -0.28f, 1f, 0.28f, 0.1f, INK),
                Decor(DecorKind.PIP, 0.28f, 1f, -0.28f, 0.1f, INK), Decor(DecorKind.PIP, -0.28f, 1f, -0.28f, 0.1f, INK),
            )),
        SolidDef("hourglass", "Hourglass", SolidCategory.BASICS, 2, true, 0xFFFFF6DC.toInt(),
            Sdf.lathe(-0.95f, 0.95f, 0.08f) { y -> 0.36f + 0.56f * y * y }),
        SolidDef("drop", "Drop", SolidCategory.BASICS, 1, true, 0xFFE2F2FF.toInt(),
            smooth(0.4f, sphere(0.76f, 0f, -0.2f, 0f), roundCone(0.5f, 0.06f, 0.92f, y0 = 0.08f))),

        // ------------------------------------------------------------------ treats
        SolidDef("icecream", "Ice Cream", SolidCategory.TREATS, 2, true, 0xFFFFF0E2.toInt(),
            smooth(0.12f, roundCone(0.1f, 0.55f, 1.0f, y0 = -1.0f), sphere(0.62f, 0f, 0.25f, 0f), sphere(0.42f, 0f, 0.76f, 0f)),
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, RED, 0.04f))),
        SolidDef("pear", "Pear", SolidCategory.TREATS, 1, true, 0xFFF2F8D2.toInt(),
            smooth(0.4f, sphere(0.72f, 0f, -0.3f, 0f), sphere(0.48f, 0f, 0.4f, 0f)),
            listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.05f, BROWN, 0.3f))),
        SolidDef("macaron", "Macaron", SolidCategory.TREATS, 1, false, 0xFFFFE2EE.toInt(),
            smooth(0.1f, roundCyl(0.95f, 0.22f, 0.2f, 0f, 0.3f, 0f), roundCyl(0.95f, 0.22f, 0.2f, 0f, -0.3f, 0f), roundCyl(0.82f, 0.22f, 0.1f))),
        SolidDef("pudding", "Pudding", SolidCategory.TREATS, 1, true, 0xFFFFF2C8.toInt(),
            Sdf.lathe(-0.7f, 0.55f, 0.1f) { y -> 0.95f - 0.32f * ((y + 0.7f) / 1.25f) },
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.15f, RED, 0.05f))),
        SolidDef("carrot", "Carrot", SolidCategory.TREATS, 2, true, 0xFFFFE6CC.toInt(),
            spike(0f, 0.72f, 0f, 0f, -1.05f, 0f, 0.52f, 0.12f),
            listOf(Decor(DecorKind.CONE, 0.2f, 1f, 0f, 0.07f, LEAF, 0.36f), Decor(DecorKind.CONE, -0.15f, 1f, 0.15f, 0.07f, LEAF, 0.4f),
                Decor(DecorKind.CONE, -0.05f, 1f, -0.2f, 0.07f, LEAF, 0.32f))),
        SolidDef("tomato", "Tomato", SolidCategory.TREATS, 0, true, 0xFFFFE0DC.toInt(),
            Sdf.bumps(ellipsoid(1.0f, 0.8f, 1.0f), 0.04f, Sdf.lobes(6)),
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.13f, LEAF, 0.0f))),
        SolidDef("cake", "Birthday Cake", SolidCategory.TREATS, 1, true, 0xFFFFF0F4.toInt(), roundCyl(0.95f, 0.55f, 0.14f),
            listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, 0xFF7FC8FF.toInt(), 0.36f), Decor(DecorKind.BALL, 0f, 1f, 0f, 0.07f, GOLD, 0.42f))),
        SolidDef("orange", "Orange", SolidCategory.TREATS, 0, false, 0xFFFFEBCC.toInt(), sphere(0.96f),
            listOf(Decor(DecorKind.BALL, 0.1f, 1f, 0.05f, 0.1f, LEAF, 0.02f))),
        SolidDef("eggplant", "Eggplant", SolidCategory.TREATS, 1, true, 0xFFF0E2FF.toInt(),
            smooth(0.45f, sphere(0.62f, 0f, -0.35f, 0f), sphere(0.42f, 0.1f, 0.42f, 0f)),
            listOf(Decor(DecorKind.CONE, 0.1f, 1f, 0f, 0.1f, LEAF, 0.22f))),
        SolidDef("honeypot", "Honey Pot", SolidCategory.TREATS, 1, true, 0xFFFFF1C2.toInt(),
            Sdf.lathe(-0.9f, 0.72f, 0.08f) { y -> if (y > 0.5f) 0.55f else 0.6f + 0.33f * kotlin.math.sin(3.1416f * (y + 0.9f) / 1.4f) },
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.12f, GOLD, 0.04f))),

        // ------------------------------------------------------------------ animals
        SolidDef("bunny", "Bunny", SolidCategory.ANIMALS, 2, true, NEUTRAL,
            smooth(0.12f, sphere(0.85f), spike(0.3f, 0.6f, 0f, 0.38f, 1.35f, -0.05f, 0.2f, 0.13f), spike(-0.3f, 0.6f, 0f, -0.38f, 1.35f, -0.05f, 0.2f, 0.13f)),
            eyes(0.3f, 0.2f, 0.9f, 0.09f) + Decor(DecorKind.BALL, 0f, -0.02f, 1f, 0.06f, PINK, 0.02f)),
        SolidDef("mouse", "Mouse", SolidCategory.ANIMALS, 1, true, 0xFFF0F0F4.toInt(),
            smooth(0.1f, sphere(0.85f), sphere(0.38f, 0.62f, 0.62f, -0.05f), sphere(0.38f, -0.62f, 0.62f, -0.05f)),
            eyes(0.28f, 0.2f, 0.9f, 0.08f) + Decor(DecorKind.BALL, 0f, -0.05f, 1f, 0.07f, PINK, 0.02f)),
        SolidDef("panda", "Panda", SolidCategory.ANIMALS, 1, true, NEUTRAL,
            smooth(0.15f, sphere(0.9f), sphere(0.3f, 0.62f, 0.7f, 0f), sphere(0.3f, -0.62f, 0.7f, 0f)),
            listOf(Decor(DecorKind.PIP, 0.3f, 0.25f, 0.9f, 0.2f, INK), Decor(DecorKind.PIP, -0.3f, 0.25f, 0.9f, 0.2f, INK),
                Decor(DecorKind.PIP, 0.62f, 0.7f, 0f, 0.26f, INK), Decor(DecorKind.PIP, -0.62f, 0.7f, 0f, 0.26f, INK),
                Decor(DecorKind.BALL, 0f, -0.08f, 1f, 0.09f, INK, 0.02f)) + eyes(0.3f, 0.25f, 0.9f, 0.07f)),
        SolidDef("penguin", "Penguin", SolidCategory.ANIMALS, 1, true, 0xFFE6ECF6.toInt(),
            smooth(0.45f, sphere(0.78f, 0f, -0.2f, 0f), sphere(0.52f, 0f, 0.5f, 0f)),
            eyes(0.2f, 0.62f, 0.82f, 0.08f) + Decor(DecorKind.CONE, 0f, 0.48f, 1f, 0.08f, ORANGE, 0.2f)),
        SolidDef("octopus", "Octopus", SolidCategory.ANIMALS, 2, true, 0xFFFFE2EC.toInt(),
            smooth(0.2f, sphere(0.78f, 0f, 0.15f, 0f), *Array(6) { k ->
                val a = k * 2.0 * PI / 6
                val cx = (cos(a) * 0.45).toFloat()
                val cz = (sin(a) * 0.45).toFloat()
                spike(cx, -0.3f, cz, cx * 1.9f, -1.0f, cz * 1.9f, 0.24f, 0.1f)
            }),
            eyes(0.25f, 0.3f, 0.9f, 0.1f)),
        SolidDef("snail", "Snail", SolidCategory.ANIMALS, 2, true, 0xFFF6EAD8.toInt(),
            smooth(0.15f, sphere(0.72f, 0f, 0.15f, -0.2f), capsule(0f, -0.55f, -0.6f, 0f, -0.45f, 0.95f, 0.28f),
                spike(0.12f, -0.3f, 0.85f, 0.2f, 0.25f, 1.0f, 0.08f, 0.06f), spike(-0.12f, -0.3f, 0.85f, -0.2f, 0.25f, 1.0f, 0.08f, 0.06f)),
            eyes(0.2f, 0.25f, 1f, 0.07f)),
        SolidDef("hedgehog", "Hedgehog", SolidCategory.ANIMALS, 2, true, 0xFFF3E6D6.toInt(),
            smooth(0.2f, Sdf.bumps(ellipsoid(0.95f, 0.75f, 0.95f), 0.13f) { x, y, z -> if (z < 0.45f) Sdf.rays(5)(x, y, z) else 0f },
                sphere(0.38f, 0f, -0.1f, 0.85f)),
            eyes(0.2f, 0.05f, 1f, 0.07f) + Decor(DecorKind.BALL, 0f, -0.12f, 1f, 0.07f, INK, 0.12f)),
        SolidDef("ladybug", "Ladybug", SolidCategory.ANIMALS, 1, true, 0xFFFFDCD8.toInt(),
            smooth(0.15f, Sdf.floor(ellipsoid(0.95f, 0.72f, 1.05f), -0.3f), sphere(0.38f, 0f, -0.15f, 0.88f)),
            listOf(Decor(DecorKind.PIP, 0.4f, 0.8f, 0.1f, 0.13f, INK), Decor(DecorKind.PIP, -0.4f, 0.8f, -0.2f, 0.13f, INK),
                Decor(DecorKind.PIP, 0.3f, 0.7f, -0.6f, 0.12f, INK), Decor(DecorKind.PIP, -0.2f, 0.9f, 0.4f, 0.11f, INK)) +
                eyes(0.14f, -0.05f, 1f, 0.06f)),
        SolidDef("bee", "Bumble Bee", SolidCategory.ANIMALS, 1, true, 0xFFFFF0B8.toInt(), ellipsoid(0.78f, 0.78f, 1.02f),
            eyes(0.3f, 0.25f, 0.92f, 0.1f) + listOf(Decor(DecorKind.BALL, 0.35f, 1f, -0.1f, 0.22f, 0xFFE6F6FF.toInt(), 0.12f),
                Decor(DecorKind.BALL, -0.35f, 1f, -0.1f, 0.22f, 0xFFE6F6FF.toInt(), 0.12f))),
        SolidDef("dino", "Dino", SolidCategory.ANIMALS, 2, true, 0xFFE2F6D8.toInt(),
            smooth(0.2f, ellipsoid(0.62f, 0.55f, 0.85f, 0f, -0.2f, -0.1f), spike(0f, 0f, 0.4f, 0f, 0.75f, 0.75f, 0.3f, 0.24f),
                spike(0f, -0.25f, -0.7f, 0f, -0.35f, -1.25f, 0.3f, 0.08f)),
            eyes(0.17f, 0.82f, 0.72f, 0.07f)),

        // ------------------------------------------------------------------ things
        SolidDef("bulb", "Light Bulb", SolidCategory.THINGS, 1, true, 0xFFFFF8D0.toInt(),
            smooth(0.2f, sphere(0.8f, 0f, 0.2f, 0f), roundCyl(0.38f, 0.3f, 0.08f, 0f, -0.68f, 0f))),
        SolidDef("kettle", "Kettle", SolidCategory.THINGS, 2, true, 0xFFE8F4F8.toInt(),
            smooth(0.12f, Sdf.lathe(-0.8f, 0.55f, 0.1f) { y -> 0.9f - 0.25f * ((y + 0.8f) / 1.35f) }, spike(0.6f, -0.1f, 0f, 1.15f, 0.35f, 0f, 0.18f, 0.08f)),
            listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.13f, INK, 0.05f))),
        SolidDef("hat", "Top Hat", SolidCategory.THINGS, 2, true, 0xFFEDE6F6.toInt(),
            smooth(0.12f, roundCyl(1.15f, 0.14f, 0.12f, 0f, -0.45f, 0f), roundCyl(0.62f, 0.62f, 0.24f, 0f, 0.12f, 0f))),
        SolidDef("boat", "Boat", SolidCategory.THINGS, 2, true, 0xFFE6F2FF.toInt(),
            smooth(0.12f, Sdf.floor(ellipsoid(0.62f, 0.5f, 1.15f, 0f, -0.1f, 0f), -0.55f), roundBox(0.38f, 0.32f, 0.42f, 0.14f, 0f, 0.35f, -0.15f)),
            listOf(Decor(DecorKind.PIP, 0.2f, 0.5f, 1f, 0.08f, SKYBLUE), Decor(DecorKind.PIP, -0.2f, 0.5f, 1f, 0.08f, SKYBLUE))),
        SolidDef("car", "Little Car", SolidCategory.THINGS, 2, true, 0xFFFFE6E0.toInt(),
            smooth(0.12f, roundBox(0.62f, 0.32f, 1.0f, 0.24f, 0f, -0.15f, 0f), roundBox(0.5f, 0.3f, 0.55f, 0.2f, 0f, 0.3f, -0.12f)),
            listOf(Decor(DecorKind.BALL, 0.65f, -0.4f, 0.6f, 0.18f, INK, 0f), Decor(DecorKind.BALL, -0.65f, -0.4f, 0.6f, 0.18f, INK, 0f),
                Decor(DecorKind.BALL, 0.65f, -0.4f, -0.6f, 0.18f, INK, 0f), Decor(DecorKind.BALL, -0.65f, -0.4f, -0.6f, 0.18f, INK, 0f))),
        SolidDef("tv", "Retro TV", SolidCategory.THINGS, 1, true, 0xFFFFF1E6.toInt(), roundBox(0.95f, 0.75f, 0.6f, 0.26f),
            listOf(Decor(DecorKind.PIP, 0f, 0.05f, 1f, 0.42f, 0xFF3A4A6A.toInt()), Decor(DecorKind.CONE, 0.3f, 1f, 0f, 0.03f, INK, 0.45f),
                Decor(DecorKind.CONE, -0.3f, 1f, 0f, 0.03f, INK, 0.45f))),
        SolidDef("gift", "Gift Box", SolidCategory.THINGS, 0, false, 0xFFFFE8F2.toInt(), roundBox(0.8f, 0.8f, 0.8f, 0.18f),
            listOf(Decor(DecorKind.BALL, 0.15f, 1f, 0f, 0.16f, RED, 0.04f), Decor(DecorKind.BALL, -0.15f, 1f, 0f, 0.16f, RED, 0.04f))),
        SolidDef("cactus", "Cactus", SolidCategory.THINGS, 2, true, 0xFFE4F6DC.toInt(),
            smooth(0.15f, capsule(0f, -0.9f, 0f, 0f, 0.72f, 0f, 0.44f), capsule(0.4f, -0.05f, 0f, 0.66f, 0.55f, 0f, 0.22f),
                capsule(-0.4f, 0.1f, 0f, -0.64f, 0.58f, 0f, 0.22f))),
        SolidDef("tree", "Tree", SolidCategory.THINGS, 1, true, 0xFFE6F6DE.toInt(),
            smooth(0.2f, sphere(0.75f, 0f, 0.35f, 0f), sphere(0.5f, 0.45f, 0.05f, 0.2f), sphere(0.5f, -0.45f, 0.05f, -0.2f), capsule(0f, -0.95f, 0f, 0f, -0.2f, 0f, 0.26f))),
        SolidDef("pawn", "Chess Pawn", SolidCategory.THINGS, 2, true, 0xFFF4F0E8.toInt(),
            smooth(0.2f, Sdf.lathe(-0.95f, 0.25f, 0.06f) { y -> if (y < -0.6f) 0.68f else 0.32f + 0.36f * ((-0.2f - y) / 0.4f).coerceIn(0f, 1f) }, sphere(0.4f, 0f, 0.55f, 0f))),

        // ------------------------------------------------------------------ sky
        SolidDef("earth", "Little Earth", SolidCategory.SKY, 0, false, 0xFFE0F0FF.toInt(),
            Sdf.bumps(sphere(0.95f), 0.04f) { x, y, z -> if (sin(x * 4f + 1f) * sin(y * 5f) * sin(z * 3.5f + 2f) > 0.15f) 1f else 0f }),
        SolidDef("giant", "Gas Giant", SolidCategory.SKY, 0, false, 0xFFFFE8D2.toInt(), ellipsoid(1.0f, 0.9f, 1.0f)),
        SolidDef("twinkle", "Twinkle Star", SolidCategory.SKY, 2, false, 0xFFFFF7D2.toInt(), Sdf.puff(Sdf.star2(4, 0.45f, 1.1f), 0.38f, 0.3f)),
        SolidDef("satellite", "Satellite", SolidCategory.SKY, 2, false, 0xFFEAF0F8.toInt(),
            smooth(0.12f, roundBox(0.46f, 0.46f, 0.46f, 0.14f), roundBox(1.2f, 0.14f, 0.42f, 0.1f))),
        SolidDef("meteor", "Meteor", SolidCategory.SKY, 1, false, 0xFFF0E4DA.toInt(),
            Sdf.bumps(sphere(0.88f), 0.16f) { x, y, z -> sin(x * 4.1f) * sin(y * 3.3f + 1f) * sin(z * 4.7f) }),
        SolidDef("raincloud", "Rain Cloud", SolidCategory.SKY, 1, true, 0xFFEAEEF6.toInt(),
            smooth(0.32f, sphere(0.62f, 0f, 0.15f, 0f), sphere(0.5f, 0.55f, 0f, 0f), sphere(0.5f, -0.55f, 0f, 0f), sphere(0.45f, 0f, 0f, 0.4f)),
            listOf(Decor(DecorKind.BALL, 0.3f, -1f, 0.2f, 0.1f, SKYBLUE, 0.3f), Decor(DecorKind.BALL, -0.25f, -1f, -0.1f, 0.1f, SKYBLUE, 0.5f),
                Decor(DecorKind.BALL, 0f, -1f, 0.35f, 0.09f, SKYBLUE, 0.7f))),
        SolidDef("sunflower", "Sunflower", SolidCategory.SKY, 2, false, 0xFFFFF0B8.toInt(), Sdf.puff(Sdf.star2(12, 0.72f, 1.05f, 1.2f), 0.3f, 0.24f),
            listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.42f, BROWN), Decor(DecorKind.PIP, 0f, 0f, -1f, 0.42f, BROWN))),
        SolidDef("snowflake", "Snowflake", SolidCategory.SKY, 2, false, 0xFFEAF6FF.toInt(), Sdf.puff(Sdf.star2(6, 0.38f, 1.1f, 3f), 0.3f, 0.24f)),
        SolidDef("atom", "Atom", SolidCategory.SKY, 0, false, 0xFFE8F0FF.toInt(), sphere(0.9f),
            listOf(Decor(DecorKind.RING, 0f, 1f, 0.2f, 0.1f, SKYBLUE, 1.4f), Decor(DecorKind.RING, 0.85f, -0.5f, 0.2f, 0.1f, PINK, 1.4f),
                Decor(DecorKind.RING, -0.85f, -0.5f, 0.2f, 0.1f, GOLD, 1.4f))),
        SolidDef("pulsar", "Pulsar", SolidCategory.SKY, 2, false, 0xFFEFE8FF.toInt(),
            smooth(0.2f, sphere(0.76f), spike(0f, 0.6f, 0f, 0f, 1.25f, 0f, 0.36f, 0.06f), spike(0f, -0.6f, 0f, 0f, -1.25f, 0f, 0.36f, 0.06f))),
        SolidDef("kite", "Kite", SolidCategory.SKY, 1, true, 0xFFFFE6EC.toInt(), Sdf.scaled(Sdf.octahedron(1.1f, 0.12f), 0.9f, 1.15f, 0.5f)),
        SolidDef("hotair", "Hot-Air Balloon", SolidCategory.SKY, 1, true, 0xFFFFEED8.toInt(),
            smooth(0.15f, ellipsoid(0.86f, 0.96f, 0.86f, 0f, 0.2f, 0f), roundCone(0.34f, 0.46f, 0.36f, y0 = -1.0f))),
        SolidDef("dome", "Moon Base", SolidCategory.SKY, 1, false, 0xFFF0F2F8.toInt(), Sdf.floor(sphere(1.0f), -0.35f),
            listOf(Decor(DecorKind.PIP, 0f, 0.2f, 1f, 0.16f, SKYBLUE), Decor(DecorKind.PIP, 0.85f, 0.2f, 0.4f, 0.14f, SKYBLUE))),
        SolidDef("blob", "Space Blob", SolidCategory.SKY, 2, false, 0xFFEADFFF.toInt(),
            Sdf.bumps(sphere(0.84f), 0.2f) { x, y, z -> sin(x * 2.2f + 0.5f) * cos(y * 2.6f) + 0.5f * sin(z * 3.1f) }),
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
