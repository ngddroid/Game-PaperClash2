package com.ngstudio.landrush.paperclash.io3d.engine.surface

import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.capsule
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.ellipsoid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.octahedron
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundBox
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundCone
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.roundCyl
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.smooth
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.sphere
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Sdf.spike
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.BROWN
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.GOLD
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.INK
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.LAVENDER
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.LEAF
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.NEUTRAL
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.ORANGE
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.PINK
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.RED
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.SKYBLUE
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.WHITE
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary.eyes

internal object SolidLibraryTreats {
    fun more(): List<SolidDef> = listOf(
        SolidDef("banana", "Banana Bunch", SolidCategory.TREATS, 1, true, 0xFFFFF6B8.toInt(),
            smooth(0.2f, spike(-0.4f, -0.6f, 0f, 0.4f, 0.6f, 0f, 0.35f, 0.12f), spike(0.4f, 0.6f, 0f, 0.6f, 0.85f, 0f, 0.12f, 0.05f)), listOf(Decor(DecorKind.CONE, 0.6f, 0.85f, 0f, 0.06f, BROWN, 0.2f))
        ),
        SolidDef("strawberry", "Strawberry", SolidCategory.TREATS, 1, true, 0xFFFFD6D6.toInt(),
            smooth(0.35f, sphere(0.68f, 0f, 0.2f, 0f), roundCone(0.62f, 0.12f, 0.8f, y0 = -0.65f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, LEAF, 0.05f), Decor(DecorKind.PIP, 0.3f, 0.2f, 0.8f, 0.06f, GOLD), Decor(DecorKind.PIP, -0.3f, 0.2f, 0.8f, 0.06f, GOLD))
        ),
        SolidDef("cherry_twin", "Twin Cherries", SolidCategory.TREATS, 1, true, 0xFFFFCCD4.toInt(),
            smooth(0.25f, sphere(0.55f, -0.38f, -0.2f, 0f), sphere(0.55f, 0.38f, -0.2f, 0f), capsule(0f, 0.7f, 0f, 0f, 0.1f, 0f, 0.18f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, BROWN, 0.35f), Decor(DecorKind.BALL, 0.2f, 1f, 0f, 0.12f, LEAF, 0.1f))
        ),
        SolidDef("grape_cluster", "Grape Bunch", SolidCategory.TREATS, 2, true, 0xFFF2E2FF.toInt(),
            smooth(0.2f, sphere(0.45f, 0f, 0.35f, 0f), sphere(0.42f, 0.32f, 0.2f, 0f), sphere(0.42f, -0.32f, 0.2f, 0f), sphere(0.4f, 0.25f, -0.15f, 0f), sphere(0.4f, -0.25f, -0.15f, 0f), sphere(0.36f, 0f, -0.45f, 0f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, BROWN, 0.25f), Decor(DecorKind.BALL, 0.25f, 1f, 0f, 0.12f, LEAF, 0.08f))
        ),
        SolidDef("watermelon", "Melon Wedge", SolidCategory.TREATS, 1, true, 0xFFFFDCE0.toInt(),
            smooth(0.18f, roundCone(0.85f, 0.2f, 0.95f, y0 = -0.5f), roundBox(0.85f, 0.5f, 0.42f, 0.18f)), listOf(Decor(DecorKind.PIP, 0.2f, 0.1f, 0.8f, 0.08f, INK), Decor(DecorKind.PIP, -0.2f, -0.1f, 0.8f, 0.08f, INK))
        ),
        SolidDef("pineapple", "Pineapple", SolidCategory.TREATS, 1, true, 0xFFFFF2C4.toInt(),
            Sdf.bumps(ellipsoid(0.82f, 1.02f, 0.82f), 0.06f, Sdf.lobes(8)), listOf(Decor(DecorKind.CONE, 0.2f, 1f, 0f, 0.08f, LEAF, 0.4f), Decor(DecorKind.CONE, -0.2f, 1f, 0.1f, 0.08f, LEAF, 0.42f), Decor(DecorKind.CONE, 0f, 1f, -0.2f, 0.08f, LEAF, 0.38f))
        ),
        SolidDef("avocado", "Avocado", SolidCategory.TREATS, 0, true, 0xFFEBF5DC.toInt(),
            smooth(0.42f, sphere(0.72f, 0f, -0.25f, 0f), sphere(0.5f, 0f, 0.45f, 0f)), listOf(Decor(DecorKind.BALL, 0f, -0.15f, 0.82f, 0.28f, BROWN, 0f))
        ),
        SolidDef("peach", "Sweet Peach", SolidCategory.TREATS, 0, true, 0xFFFFE4DC.toInt(),
            Sdf.bumps(sphere(0.92f), 0.06f, Sdf.lobes(2)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.05f, BROWN, 0.28f), Decor(DecorKind.BALL, 0.2f, 1f, 0.05f, 0.12f, LEAF, 0.12f))
        ),
        SolidDef("mango", "Mango", SolidCategory.TREATS, 0, false, 0xFFFFF0C2.toInt(),
            smooth(0.35f, ellipsoid(0.78f, 1.0f, 0.68f), sphere(0.4f, 0.25f, 0.2f, 0f))
        ),
        SolidDef("kiwi", "Kiwi Fruit", SolidCategory.TREATS, 0, false, 0xFFEBF2DC.toInt(),
            ellipsoid(0.82f, 0.98f, 0.82f), listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.28f, 0xFF7A4B2A.toInt()), Decor(DecorKind.BALL, 0f, 0f, 1f, 0.12f, 0xFFE2F0B8.toInt(), 0.02f))
        ),
        SolidDef("plum", "Plum", SolidCategory.TREATS, 0, true, 0xFFF3E2F5.toInt(),
            Sdf.bumps(sphere(0.92f), 0.05f, Sdf.lobes(2)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.05f, BROWN, 0.25f))
        ),
        SolidDef("pomegranate", "Pomegranate", SolidCategory.TREATS, 1, true, 0xFFFFD6DC.toInt(),
            smooth(0.2f, sphere(0.9f), roundCone(0.35f, 0.18f, 0.35f, y0 = 0.82f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, RED, 0.12f))
        ),
        SolidDef("fig", "Fresh Fig", SolidCategory.TREATS, 1, true, 0xFFEFE0EB.toInt(),
            smooth(0.4f, sphere(0.75f, 0f, -0.2f, 0f), roundCone(0.45f, 0.12f, 0.65f, y0 = 0.15f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, 0xFF4CB050.toInt(), 0.22f))
        ),
        SolidDef("coconut", "Coconut", SolidCategory.TREATS, 0, false, 0xFFF5EFEB.toInt(),
            sphere(0.94f), listOf(Decor(DecorKind.PIP, 0.2f, 0.8f, 0f, 0.08f, BROWN), Decor(DecorKind.PIP, -0.2f, 0.8f, 0f, 0.08f, BROWN), Decor(DecorKind.PIP, 0f, 0.8f, 0.2f, 0.08f, BROWN))
        ),
        SolidDef("papaya", "Papaya", SolidCategory.TREATS, 1, true, 0xFFFFE7CE.toInt(),
            smooth(0.42f, ellipsoid(0.78f, 1.05f, 0.78f), sphere(0.45f, 0f, -0.3f, 0f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, LEAF, 0.2f))
        ),
        SolidDef("lime", "Key Lime", SolidCategory.TREATS, 0, false, 0xFFEFFADC.toInt(),
            smooth(0.25f, sphere(0.85f), sphere(0.22f, 0f, 0f, 0.88f), sphere(0.22f, 0f, 0f, -0.88f))
        ),
        SolidDef("grapefruit", "Grapefruit", SolidCategory.TREATS, 0, false, 0xFFFFE6DC.toInt(),
            sphere(0.98f), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.08f, LEAF, 0.02f))
        ),
        SolidDef("raspberry", "Raspberry", SolidCategory.TREATS, 1, true, 0xFFFFCCD8.toInt(),
            Sdf.bumps(sphere(0.86f), 0.14f, Sdf.lobes(6)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, LEAF, 0.04f))
        ),
        SolidDef("blueberry", "Blueberry", SolidCategory.TREATS, 0, false, 0xFFE2E8F8.toInt(),
            Sdf.carve(sphere(0.92f), 0.18f, sphere(0.28f, 0f, 0.95f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.12f, 0xFF3A4A7A.toInt(), 0.02f))
        ),
        SolidDef("blackberry", "Blackberry", SolidCategory.TREATS, 1, true, 0xFFE8E0F0.toInt(),
            Sdf.bumps(sphere(0.86f), 0.15f, Sdf.lobes(7)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, LEAF, 0.04f))
        ),
        SolidDef("cherry_single", "Cherry", SolidCategory.TREATS, 0, true, 0xFFFFD0D6.toInt(),
            Sdf.carve(sphere(0.92f), 0.2f, sphere(0.26f, 0f, 0.98f, 0f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.05f, BROWN, 0.38f), Decor(DecorKind.BALL, 0.2f, 1f, 0f, 0.12f, LEAF, 0.15f))
        ),
        SolidDef("apricot", "Apricot", SolidCategory.TREATS, 0, true, 0xFFFFF2D0.toInt(),
            Sdf.bumps(sphere(0.92f), 0.05f, Sdf.lobes(2)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.05f, BROWN, 0.2f))
        ),
        SolidDef("guava", "Guava", SolidCategory.TREATS, 0, false, 0xFFEBF7E2.toInt(),
            ellipsoid(0.86f, 0.95f, 0.86f), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, LEAF, 0.02f))
        ),
        SolidDef("cantaloupe", "Cantaloupe", SolidCategory.TREATS, 0, false, 0xFFFFEED0.toInt(),
            sphere(0.96f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.04f, 0xFFC8A870.toInt(), 0.97f))
        ),
        SolidDef("dragonfruit", "Dragonfruit", SolidCategory.TREATS, 2, true, 0xFFFFD2E4.toInt(),
            smooth(0.18f, ellipsoid(0.82f, 1.02f, 0.82f), spike(0.5f, 0.2f, 0f, 0.85f, 0.5f, 0f, 0.18f, 0.05f), spike(-0.5f, 0.2f, 0f, -0.85f, 0.5f, 0f, 0.18f, 0.05f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.08f, LEAF, 0.25f))
        ),
        SolidDef("starfruit", "Starfruit", SolidCategory.TREATS, 1, false, 0xFFFFF8BE.toInt(),
            Sdf.puff(Sdf.star2(5, 0.6f, 1.08f), 0.5f, 0.25f)
        ),
        SolidDef("pepper_bell", "Bell Pepper", SolidCategory.TREATS, 1, true, 0xFFFFE2DC.toInt(),
            Sdf.bumps(ellipsoid(0.9f, 0.92f, 0.9f), 0.08f, Sdf.lobes(4)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.08f, LEAF, 0.32f))
        ),
        SolidDef("chili_pepper", "Chili Pepper", SolidCategory.TREATS, 1, true, 0xFFFFD8D8.toInt(),
            smooth(0.25f, sphere(0.55f), spike(0f, 0.55f, 0f, 0.22f, -0.82f, 0.18f, 0.42f, 0.14f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.07f, LEAF, 0.28f))
        ),
        SolidDef("pizza_slice", "Pizza Slice", SolidCategory.TREATS, 1, true, 0xFFFFF0D2.toInt(),
            smooth(0.16f, Sdf.puff(Sdf.triangle2(1.05f, 0.2f), 0.28f, 0.16f), roundCyl(0.85f, 0.2f, 0.1f, 0f, -0.4f, 0f)), listOf(Decor(DecorKind.PIP, 0f, 0.1f, 0.5f, 0.14f, RED), Decor(DecorKind.PIP, 0.25f, 0.1f, -0.1f, 0.12f, RED), Decor(DecorKind.PIP, -0.2f, 0.1f, -0.2f, 0.12f, RED))
        ),
        SolidDef("cheese_wedge", "Cheese Wedge", SolidCategory.TREATS, 1, true, 0xFFFFF4B8.toInt(),
            smooth(0.25f, sphere(0.5f), Sdf.carve(Sdf.puff(Sdf.triangle2(1.05f, 0.22f), 0.45f, 0.25f), 0.12f, sphere(0.18f, 0.35f, 0f, 0.35f)))
        ),
        SolidDef("bao_bun", "Steamed Bao", SolidCategory.TREATS, 0, true, 0xFFFFFFFA.toInt(),
            smooth(0.25f, ellipsoid(0.96f, 0.68f, 0.96f), sphere(0.35f, 0f, 0.52f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.08f, GOLD, 0.02f))
        ),
        SolidDef("sushi_nigiri", "Nigiri Sushi", SolidCategory.TREATS, 1, true, 0xFFFFF6EE.toInt(),
            smooth(0.18f, roundBox(0.55f, 0.35f, 0.85f, 0.22f, 0f, -0.1f, 0f), roundBox(0.5f, 0.18f, 0.88f, 0.18f, 0f, 0.26f, 0f)), listOf(Decor(DecorKind.RING, 1f, 0f, 0f, 0.08f, 0xFF26263A.toInt(), 0.65f))
        ),
        SolidDef("sushi_maki", "Maki Roll", SolidCategory.TREATS, 0, true, 0xFFF8FAF6.toInt(),
            roundCyl(0.85f, 0.55f, 0.2f), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.22f, 0xFFFF7FA0.toInt(), 0f), Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, 0xFF26263A.toInt(), 0.86f))
        ),
        SolidDef("dango", "Dango Skewer", SolidCategory.TREATS, 1, true, 0xFFFFF4F6.toInt(),
            smooth(0.18f, sphere(0.42f, 0f, -0.52f, 0f), sphere(0.44f, 0f, 0f, 0f), sphere(0.42f, 0f, 0.52f, 0f), capsule(0f, -0.92f, 0f, 0f, 0.92f, 0f, 0.08f))
        ),
        SolidDef("taiyaki", "Taiyaki", SolidCategory.TREATS, 2, true, 0xFFFFECD2.toInt(),
            smooth(0.2f, ellipsoid(0.55f, 0.76f, 0.98f), spike(0f, 0f, -0.75f, 0f, 0f, -1.22f, 0.25f, 0.45f)), eyes(0.32f, 0.2f, 0.6f, 0.07f)
        ),
        SolidDef("mochi", "Sweet Mochi", SolidCategory.TREATS, 0, true, 0xFFF6F8ED.toInt(),
            ellipsoid(0.95f, 0.68f, 0.95f), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.08f, PINK, 0.02f))
        ),
        SolidDef("boba_cup", "Boba Cup", SolidCategory.TREATS, 1, true, 0xFFFFF4EC.toInt(),
            smooth(0.15f, roundCone(0.58f, 0.74f, 0.95f, y0 = -0.55f), roundCyl(0.76f, 0.12f, 0.08f, 0f, 0.45f, 0f)), listOf(Decor(DecorKind.CONE, 0.1f, 1f, 0f, 0.08f, SKYBLUE, 0.45f), Decor(DecorKind.PIP, 0.25f, -0.4f, 0.8f, 0.08f, INK), Decor(DecorKind.PIP, -0.25f, -0.4f, 0.8f, 0.08f, INK))
        ),
        SolidDef("tamago_block", "Tamago Yaki", SolidCategory.TREATS, 1, true, 0xFFFFF7C4.toInt(),
            roundBox(0.85f, 0.48f, 0.62f, 0.18f), listOf(Decor(DecorKind.RING, 1f, 0f, 0f, 0.08f, INK, 0.72f))
        ),
        SolidDef("ramen_bowl", "Ramen Bowl", SolidCategory.TREATS, 1, true, 0xFFFFFBF0.toInt(),
            smooth(0.18f, Sdf.floor(sphere(0.92f), -0.2f), roundCyl(0.55f, 0.2f, 0.08f, 0f, -0.55f, 0f)), listOf(Decor(DecorKind.BALL, 0.2f, 1f, 0.1f, 0.18f, GOLD, 0f), Decor(DecorKind.CONE, -0.3f, 1f, 0f, 0.05f, BROWN, 0.5f))
        ),
        SolidDef("gyoza", "Gyoza", SolidCategory.TREATS, 1, true, 0xFFFFF8E6.toInt(),
            smooth(0.18f, Sdf.floor(ellipsoid(0.95f, 0.65f, 0.6f), -0.2f), spike(0f, 0.45f, 0f, 0f, 0.8f, 0f, 0.4f, 0.08f)), listOf(Decor(DecorKind.PIP, 0f, -0.2f, 0.8f, 0.12f, BROWN))
        ),
        SolidDef("dimsum_shumai", "Shumai", SolidCategory.TREATS, 1, true, 0xFFFFF6D8.toInt(),
            smooth(0.16f, roundCone(0.65f, 0.75f, 0.78f, y0 = -0.45f), sphere(0.42f, 0f, 0.35f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.12f, ORANGE, 0.02f))
        ),
        SolidDef("teacup", "Tea Cup", SolidCategory.TREATS, 1, true, 0xFFF6FBF7.toInt(),
            smooth(0.16f, roundCone(0.55f, 0.78f, 0.75f, y0 = -0.45f), roundCyl(0.52f, 0.14f, 0.06f, 0f, -0.48f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.05f, LEAF, 0.72f))
        ),
        SolidDef("teapot_cute", "Cute Teapot", SolidCategory.TREATS, 2, true, 0xFFF4F8FA.toInt(),
            smooth(0.2f, sphere(0.78f), spike(0.5f, 0.1f, 0f, 1.05f, 0.4f, 0f, 0.2f, 0.08f), roundCone(0.42f, 0.15f, 0.3f, y0 = 0.75f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.12f, GOLD, 0.12f))
        ),
        SolidDef("coffee_mug", "Coffee Mug", SolidCategory.TREATS, 1, true, 0xFFFFF2E6.toInt(),
            smooth(0.15f, roundCyl(0.74f, 0.68f, 0.15f), capsule(0.65f, 0.3f, 0f, 0.65f, -0.3f, 0f, 0.18f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.22f, BROWN, 0f))
        ),
        SolidDef("soda_can", "Soda Can", SolidCategory.TREATS, 0, true, 0xFFFFEBE8.toInt(),
            roundCyl(0.68f, 0.88f, 0.16f), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.18f, 0xFF9E9E9E.toInt()))
        ),
        SolidDef("milk_carton", "Milk Carton", SolidCategory.TREATS, 1, true, 0xFFF6F8FD.toInt(),
            smooth(0.15f, roundBox(0.62f, 0.68f, 0.62f, 0.14f, 0f, -0.15f, 0f), Sdf.puff(Sdf.triangle2(0.85f, 0.15f), 0.58f, 0.12f)), listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.22f, SKYBLUE))
        ),
        SolidDef("juice_box", "Juice Box", SolidCategory.TREATS, 1, true, 0xFFFFF2DB.toInt(),
            roundBox(0.58f, 0.78f, 0.48f, 0.14f), listOf(Decor(DecorKind.CONE, 0.25f, 1f, 0f, 0.05f, RED, 0.35f))
        ),
        SolidDef("milkshake", "Milkshake", SolidCategory.TREATS, 2, true, 0xFFFFF0F5.toInt(),
            smooth(0.18f, roundCone(0.45f, 0.72f, 0.95f, y0 = -0.55f), sphere(0.48f, 0f, 0.55f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.15f, RED, 0.15f), Decor(DecorKind.CONE, 0.2f, 1f, 0f, 0.05f, SKYBLUE, 0.45f))
        ),
        SolidDef("hotdog", "Hot Dog", SolidCategory.TREATS, 1, true, 0xFFFFF0D6.toInt(),
            smooth(0.18f, roundBox(0.55f, 0.35f, 0.92f, 0.22f), capsule(0f, 0.15f, -0.98f, 0f, 0.15f, 0.98f, 0.22f)), listOf(Decor(DecorKind.PIP, 0f, 0.3f, 0f, 0.08f, GOLD))
        ),
        SolidDef("burger", "Burger", SolidCategory.TREATS, 1, true, 0xFFFFF4DA.toInt(),
            smooth(0.15f, ellipsoid(0.88f, 0.45f, 0.88f, 0f, 0.35f, 0f), roundCyl(0.88f, 0.22f, 0.1f, 0f, 0f, 0f), ellipsoid(0.88f, 0.35f, 0.88f, 0f, -0.35f, 0f)), listOf(Decor(DecorKind.PIP, 0.25f, 1f, 0.2f, 0.06f, WHITE), Decor(DecorKind.PIP, -0.2f, 1f, 0.25f, 0.06f, WHITE), Decor(DecorKind.PIP, 0f, 1f, -0.3f, 0.06f, WHITE))
        ),
        SolidDef("taco", "Crispy Taco", SolidCategory.TREATS, 1, true, 0xFFFFF6CA.toInt(),
            smooth(0.15f, roundBox(0.42f, 0.65f, 0.88f, 0.2f), sphere(0.45f, 0f, 0.35f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0.2f, 0.14f, RED, 0f), Decor(DecorKind.BALL, 0f, 1f, -0.2f, 0.14f, LEAF, 0f))
        ),
        SolidDef("burrito", "Burrito", SolidCategory.TREATS, 0, true, 0xFFFFF5E2.toInt(),
            capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.52f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, 0xFFE0D0B0.toInt(), 0.54f))
        ),
        SolidDef("sandwich", "Club Sandwich", SolidCategory.TREATS, 1, true, 0xFFFFF6DE.toInt(),
            smooth(0.15f, Sdf.puff(Sdf.triangle2(1.02f, 0.22f), 0.48f, 0.16f), roundBox(0.7f, 0.25f, 0.7f, 0.12f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.12f, RED, 0.02f))
        ),
        SolidDef("french_fries", "Fries Carton", SolidCategory.TREATS, 1, true, 0xFFFFE6D8.toInt(),
            smooth(0.16f, roundCone(0.55f, 0.75f, 0.8f, y0 = -0.55f), roundBox(0.6f, 0.45f, 0.45f, 0.14f, 0f, 0.35f, 0f)), listOf(Decor(DecorKind.CONE, 0.1f, 1f, 0f, 0.08f, GOLD, 0.35f), Decor(DecorKind.CONE, -0.15f, 1f, 0.1f, 0.08f, GOLD, 0.38f))
        ),
        SolidDef("nacho_boat", "Nacho Boat", SolidCategory.TREATS, 1, true, 0xFFFFF5C8.toInt(),
            smooth(0.18f, roundBox(0.85f, 0.28f, 0.55f, 0.18f, 0f, -0.25f, 0f), Sdf.puff(Sdf.triangle2(0.75f, 0.18f), 0.35f, 0.14f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.18f, GOLD, 0.02f))
        ),
        SolidDef("corn_cob", "Corn on Cob", SolidCategory.TREATS, 1, true, 0xFFFFF8B8.toInt(),
            Sdf.bumps(capsule(0f, -0.68f, 0f, 0f, 0.68f, 0f, 0.45f), 0.06f, Sdf.lobes(8)), listOf(Decor(DecorKind.CONE, 0f, -1f, 0f, 0.1f, LEAF, 0.25f))
        ),
        SolidDef("pancake_stack", "Pancake Stack", SolidCategory.TREATS, 1, true, 0xFFFFF2D0.toInt(),
            smooth(0.15f, roundCyl(0.88f, 0.48f, 0.14f), roundBox(0.24f, 0.15f, 0.24f, 0.08f, 0f, 0.55f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, GOLD, 0.08f))
        ),
        SolidDef("waffle", "Waffle", SolidCategory.TREATS, 0, false, 0xFFFFF0C8.toInt(),
            roundBox(0.82f, 0.35f, 0.82f, 0.2f), listOf(Decor(DecorKind.PIP, 0.3f, 1f, 0.3f, 0.12f, GOLD), Decor(DecorKind.PIP, -0.3f, 1f, 0.3f, 0.12f, GOLD), Decor(DecorKind.PIP, 0.3f, 1f, -0.3f, 0.12f, GOLD), Decor(DecorKind.PIP, -0.3f, 1f, -0.3f, 0.12f, GOLD))
        ),
        SolidDef("pretzel", "Pretzel", SolidCategory.TREATS, 1, false, 0xFFFFE4C4.toInt(),
            smooth(0.22f, roundBox(0.75f, 0.28f, 0.75f, 0.22f), sphere(0.45f)), listOf(Decor(DecorKind.PIP, 0.3f, 1f, 0.2f, 0.06f, WHITE), Decor(DecorKind.PIP, -0.3f, 1f, -0.2f, 0.06f, WHITE))
        ),
        SolidDef("baguette", "Baguette", SolidCategory.TREATS, 0, false, 0xFFFFF0D0.toInt(),
            capsule(-0.75f, 0f, 0f, 0.75f, 0f, 0f, 0.44f), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.12f, 0xFFD8B080.toInt()), Decor(DecorKind.PIP, 0.4f, 1f, 0f, 0.1f, 0xFFD8B080.toInt()), Decor(DecorKind.PIP, -0.4f, 1f, 0f, 0.1f, 0xFFD8B080.toInt()))
        ),
        SolidDef("bagel", "Seeded Bagel", SolidCategory.TREATS, 0, false, 0xFFFFF2D4.toInt(),
            roundCyl(0.88f, 0.4f, 0.28f), listOf(Decor(DecorKind.PIP, 0.4f, 1f, 0.2f, 0.06f, INK), Decor(DecorKind.PIP, -0.4f, 1f, 0.2f, 0.06f, INK), Decor(DecorKind.PIP, 0f, 1f, -0.4f, 0.06f, INK))
        ),
        SolidDef("toast", "Toast Slice", SolidCategory.TREATS, 0, true, 0xFFFFF5E0.toInt(),
            roundBox(0.78f, 0.78f, 0.35f, 0.22f), listOf(Decor(DecorKind.BALL, 0f, 0.1f, 1f, 0.18f, GOLD, 0.02f))
        ),
        SolidDef("popsicle", "Popsicle", SolidCategory.TREATS, 1, true, 0xFFFFE0EB.toInt(),
            smooth(0.18f, roundBox(0.55f, 0.65f, 0.32f, 0.18f, 0f, 0.2f, 0f), capsule(0f, -0.85f, 0f, 0f, -0.2f, 0f, 0.12f))
        ),
        SolidDef("chocolate_bar", "Choco Bar", SolidCategory.TREATS, 0, false, 0xFFEDE2DA.toInt(),
            roundBox(0.82f, 0.32f, 0.68f, 0.18f), listOf(Decor(DecorKind.PIP, 0.3f, 1f, 0.2f, 0.14f, 0xFF6A3B1A.toInt()), Decor(DecorKind.PIP, -0.3f, 1f, -0.2f, 0.14f, 0xFF6A3B1A.toInt()))
        ),
        SolidDef("candy_cane", "Candy Cane", SolidCategory.TREATS, 1, true, 0xFFFFF0F2.toInt(),
            smooth(0.25f, sphere(0.55f), capsule(0.15f, -0.7f, 0f, 0.15f, 0.45f, 0f, 0.32f), capsule(0.15f, 0.45f, 0f, -0.22f, 0.65f, 0f, 0.3f), capsule(-0.22f, 0.65f, 0f, -0.32f, 0.35f, 0f, 0.28f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, RED, 0.24f))
        ),
        SolidDef("lollipop", "Lollipop", SolidCategory.TREATS, 1, true, 0xFFFFEBF5.toInt(),
            smooth(0.2f, sphere(0.55f), roundCyl(0.72f, 0.28f, 0.18f, 0f, 0.2f, 0f), capsule(0f, -0.65f, 0f, 0f, 0.1f, 0f, 0.25f)), listOf(Decor(DecorKind.RING, 0f, 0f, 1f, 0.08f, PINK, 0.52f))
        ),
        SolidDef("jelly_cup", "Gelatin Mold", SolidCategory.TREATS, 1, true, 0xFFFFE2EE.toInt(),
            Sdf.bumps(roundCone(0.85f, 0.45f, 0.85f, y0 = -0.45f), 0.06f, Sdf.lobes(8))
        ),
        SolidDef("gingerbread", "Ginger Cookie", SolidCategory.TREATS, 1, true, 0xFFFFF0DC.toInt(),
            smooth(0.2f, sphere(0.48f, 0f, 0.45f, 0f), roundBox(0.55f, 0.55f, 0.28f, 0.18f, 0f, -0.1f, 0f)), eyes(0.18f, 0.52f, 0.8f, 0.06f) + listOf(Decor(DecorKind.BALL, 0f, 0.35f, 1f, 0.08f, RED, 0.02f))
        ),
        SolidDef("fortune_cookie", "Fortune Cookie", SolidCategory.TREATS, 1, false, 0xFFFFF2D8.toInt(),
            smooth(0.22f, sphere(0.65f), spike(0.5f, -0.3f, 0f, 0.85f, 0.4f, 0f, 0.25f, 0.1f), spike(-0.5f, -0.3f, 0f, -0.85f, 0.4f, 0f, 0.25f, 0.1f))
        ),
        SolidDef("cannoli", "Cannoli", SolidCategory.TREATS, 1, false, 0xFFFFF1DA.toInt(),
            smooth(0.18f, roundCyl(0.55f, 0.85f, 0.2f), sphere(0.48f, 0f, 0.72f, 0f), sphere(0.48f, 0f, -0.72f, 0f)), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.1f, RED))
        ),
        SolidDef("churro", "Churro", SolidCategory.TREATS, 1, true, 0xFFFFF1D6.toInt(),
            Sdf.bumps(capsule(0f, -0.75f, 0f, 0f, 0.75f, 0f, 0.38f), 0.07f, Sdf.lobes(6))
        ),
        SolidDef("fruit_tart", "Fruit Tart", SolidCategory.TREATS, 1, true, 0xFFFFF4DE.toInt(),
            smooth(0.16f, roundCone(0.88f, 0.98f, 0.38f, y0 = -0.4f), sphere(0.55f, 0f, 0.1f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.18f, RED, 0.04f), Decor(DecorKind.BALL, 0.3f, 1f, 0.1f, 0.12f, 0xFF3A4A7A.toInt(), 0.02f))
        ),
        SolidDef("eclair", "Choux Eclair", SolidCategory.TREATS, 1, false, 0xFFFFF0DA.toInt(),
            smooth(0.22f, capsule(-0.55f, 0f, 0f, 0.55f, 0f, 0f, 0.42f), roundBox(0.85f, 0.18f, 0.38f, 0.14f, 0f, 0.32f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, BROWN, 0.42f))
        ),
        SolidDef("donut_glazed", "Glazed Donut", SolidCategory.TREATS, 0, false, 0xFFFFF0E2.toInt(),
            roundCyl(0.88f, 0.38f, 0.26f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.12f, PINK, 0.65f), Decor(DecorKind.PIP, 0.4f, 1f, 0.2f, 0.06f, SKYBLUE), Decor(DecorKind.PIP, -0.3f, 1f, 0.3f, 0.06f, GOLD))
        ),
        SolidDef("cinnamon_roll", "Cinnamon Roll", SolidCategory.TREATS, 1, true, 0xFFFFF1D8.toInt(),
            smooth(0.18f, roundCyl(0.88f, 0.42f, 0.2f), sphere(0.48f, 0f, 0.2f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, WHITE, 0.55f))
        ),
        SolidDef("croissant", "Croissant", SolidCategory.TREATS, 1, false, 0xFFFFF1D2.toInt(),
            smooth(0.24f, ellipsoid(0.85f, 0.45f, 0.6f), spike(-0.4f, 0f, 0.2f, -0.85f, 0f, -0.4f, 0.32f, 0.1f), spike(0.4f, 0f, 0.2f, 0.85f, 0f, -0.4f, 0.32f, 0.1f))
        ),
        SolidDef("popcorn_tub", "Popcorn Tub", SolidCategory.TREATS, 1, true, 0xFFFFF7EA.toInt(),
            smooth(0.18f, roundCone(0.62f, 0.82f, 0.9f, y0 = -0.55f), sphere(0.55f, 0f, 0.45f, 0f)), listOf(Decor(DecorKind.BALL, 0.2f, 1f, 0.1f, 0.14f, GOLD, 0.04f), Decor(DecorKind.BALL, -0.2f, 1f, -0.1f, 0.14f, WHITE, 0.04f))
        ),
        SolidDef("sundae_cup", "Ice Sundae", SolidCategory.TREATS, 2, true, 0xFFFFF2F8.toInt(),
            smooth(0.16f, roundCone(0.52f, 0.78f, 0.85f, y0 = -0.55f), sphere(0.52f, 0f, 0.45f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.16f, RED, 0.12f), Decor(DecorKind.CONE, 0f, 1f, 0f, 0.04f, BROWN, 0.35f))
        ),
        SolidDef("marshmallow", "Marshmallow", SolidCategory.TREATS, 0, false, 0xFFFFFFFA.toInt(),
            roundBox(0.68f, 0.68f, 0.68f, 0.32f)
        ),
        SolidDef("gummy_bear", "Gummy Bear", SolidCategory.TREATS, 1, true, 0xFFFFE6EF.toInt(),
            smooth(0.18f, sphere(0.62f, 0f, 0.35f, 0f), sphere(0.72f, 0f, -0.25f, 0f), sphere(0.22f, 0.45f, 0.72f, 0f), sphere(0.22f, -0.45f, 0.72f, 0f)), eyes(0.22f, 0.42f, 0.85f, 0.06f) + listOf(Decor(DecorKind.BALL, 0f, 0.25f, 1f, 0.08f, PINK, 0.02f))
        ),
        SolidDef("cotton_candy", "Cotton Candy", SolidCategory.TREATS, 1, true, 0xFFFFE8F5.toInt(),
            smooth(0.3f, sphere(0.72f, 0f, 0.25f, 0f), sphere(0.52f, 0.32f, 0.1f, 0f), sphere(0.52f, -0.32f, 0.1f, 0f), capsule(0f, -0.85f, 0f, 0f, -0.1f, 0f, 0.1f))
        ),
    )
}
