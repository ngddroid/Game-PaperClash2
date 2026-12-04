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

internal object SolidLibraryAnimals {
    fun more(): List<SolidDef> = listOf(
        SolidDef("puppy", "Puppy", SolidCategory.ANIMALS, 0, true, 0xFFFFF2E2.toInt(),
            smooth(0.2f, sphere(0.85f), sphere(0.35f, 0.55f, 0.35f, 0f), sphere(0.35f, -0.55f, 0.35f, 0f), sphere(0.38f, 0f, -0.15f, 0.65f)), SolidLibrary.eyes(0.28f, 0.22f, 0.88f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.05f, 1f, 0.09f, INK, 0.02f))
        ),
        SolidDef("fox", "Foxy", SolidCategory.ANIMALS, 1, true, 0xFFFFE4D2.toInt(),
            smooth(0.18f, sphere(0.85f), spike(0f, -0.1f, 0.5f, 0f, -0.15f, 1.15f, 0.35f, 0.08f), spike(0.42f, 0.65f, 0f, 0.58f, 1.25f, -0.05f, 0.24f, 0.06f), spike(-0.42f, 0.65f, 0f, -0.58f, 1.25f, -0.05f, 0.24f, 0.06f)), SolidLibrary.eyes(0.28f, 0.18f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.12f, 1f, 0.08f, INK, 0.12f))
        ),
        SolidDef("wolf", "Grey Wolf", SolidCategory.ANIMALS, 1, true, 0xFFECEEF2.toInt(),
            smooth(0.18f, sphere(0.86f), spike(0f, -0.08f, 0.55f, 0f, -0.12f, 1.2f, 0.36f, 0.1f), spike(0.38f, 0.68f, 0f, 0.52f, 1.25f, 0f, 0.22f, 0.06f), spike(-0.38f, 0.68f, 0f, -0.52f, 1.25f, 0f, 0.22f, 0.06f)), SolidLibrary.eyes(0.26f, 0.2f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.1f, 1f, 0.09f, INK, 0.12f))
        ),
        SolidDef("tiger", "Tiger Cub", SolidCategory.ANIMALS, 1, true, 0xFFFFE8D0.toInt(),
            smooth(0.18f, sphere(0.88f), sphere(0.28f, 0.58f, 0.65f, 0f), sphere(0.28f, -0.58f, 0.65f, 0f), sphere(0.38f, 0f, -0.18f, 0.65f)), SolidLibrary.eyes(0.28f, 0.22f, 0.88f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.06f, 1f, 0.08f, PINK, 0.02f), Decor(DecorKind.PIP, 0.5f, 0.35f, 0.5f, 0.12f, INK), Decor(DecorKind.PIP, -0.5f, 0.35f, 0.5f, 0.12f, INK))
        ),
        SolidDef("lion", "Little Lion", SolidCategory.ANIMALS, 1, true, 0xFFFFF0D2.toInt(),
            smooth(0.2f, sphere(0.82f), Sdf.bumps(sphere(0.92f), 0.12f, Sdf.lobes(10)), sphere(0.36f, 0f, -0.18f, 0.62f)), SolidLibrary.eyes(0.26f, 0.18f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.08f, 1f, 0.09f, BROWN, 0.02f))
        ),
        SolidDef("leopard", "Leopard", SolidCategory.ANIMALS, 1, true, 0xFFFFF2D6.toInt(),
            smooth(0.18f, sphere(0.86f), sphere(0.26f, 0.55f, 0.65f, 0f), sphere(0.26f, -0.55f, 0.65f, 0f), sphere(0.35f, 0f, -0.15f, 0.65f)), SolidLibrary.eyes(0.28f, 0.2f, 0.88f, 0.08f) + listOf(Decor(DecorKind.PIP, 0.35f, 0.55f, 0.4f, 0.08f, BROWN), Decor(DecorKind.PIP, -0.35f, 0.55f, 0.4f, 0.08f, BROWN))
        ),
        SolidDef("red_panda", "Red Panda", SolidCategory.ANIMALS, 1, true, 0xFFFFE4DC.toInt(),
            smooth(0.18f, sphere(0.86f), sphere(0.32f, 0.58f, 0.62f, 0f), sphere(0.32f, -0.58f, 0.62f, 0f), capsule(0f, -0.35f, -0.6f, 0f, -0.15f, -1.15f, 0.28f)), SolidLibrary.eyes(0.28f, 0.2f, 0.86f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.06f, 1f, 0.08f, INK, 0.02f))
        ),
        SolidDef("raccoon", "Raccoon", SolidCategory.ANIMALS, 1, true, 0xFFEDF0F4.toInt(),
            smooth(0.18f, sphere(0.86f), spike(0.5f, 0.65f, 0f, 0.65f, 1.15f, 0f, 0.22f, 0.06f), spike(-0.5f, 0.65f, 0f, -0.65f, 1.15f, 0f, 0.22f, 0.06f), sphere(0.36f, 0f, -0.15f, 0.65f)), SolidLibrary.eyes(0.28f, 0.2f, 0.86f, 0.08f) + listOf(Decor(DecorKind.PIP, 0.35f, 0.2f, 0.8f, 0.16f, INK), Decor(DecorKind.PIP, -0.35f, 0.2f, 0.8f, 0.16f, INK))
        ),
        SolidDef("koala", "Koala", SolidCategory.ANIMALS, 0, true, 0xFFECEFF2.toInt(),
            smooth(0.22f, sphere(0.86f), sphere(0.42f, 0.65f, 0.55f, 0f), sphere(0.42f, -0.65f, 0.55f, 0f), sphere(0.36f, 0f, -0.1f, 0.65f)), SolidLibrary.eyes(0.28f, 0.2f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.05f, 1f, 0.14f, INK, 0.04f))
        ),
        SolidDef("sloth", "Sleepy Sloth", SolidCategory.ANIMALS, 0, true, 0xFFF0ECE6.toInt(),
            smooth(0.25f, sphere(0.85f), sphere(0.35f, 0f, -0.1f, 0.65f)), SolidLibrary.eyes(0.26f, 0.15f, 0.88f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, -0.08f, 1f, 0.08f, INK, 0.02f), Decor(DecorKind.PIP, 0.32f, 0.12f, 0.82f, 0.14f, BROWN), Decor(DecorKind.PIP, -0.32f, 0.12f, 0.82f, 0.14f, BROWN))
        ),
        SolidDef("monkey", "Monkey", SolidCategory.ANIMALS, 1, true, 0xFFFFECD8.toInt(),
            smooth(0.2f, sphere(0.85f), sphere(0.36f, 0.68f, 0.42f, 0f), sphere(0.36f, -0.68f, 0.42f, 0f), sphere(0.4f, 0f, -0.15f, 0.65f)), SolidLibrary.eyes(0.26f, 0.2f, 0.88f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.06f, 1f, 0.08f, PINK, 0.02f))
        ),
        SolidDef("gorilla", "Gorilla", SolidCategory.ANIMALS, 1, true, 0xFFE8EAF0.toInt(),
            smooth(0.22f, sphere(0.85f), roundBox(0.45f, 0.45f, 0.35f, 0.18f, 0f, 0.35f, 0.35f), sphere(0.4f, 0f, -0.2f, 0.65f)), SolidLibrary.eyes(0.22f, 0.28f, 0.88f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, -0.08f, 1f, 0.09f, INK, 0.02f))
        ),
        SolidDef("elephant", "Elephant", SolidCategory.ANIMALS, 1, true, 0xFFE8EEF5.toInt(),
            smooth(0.2f, sphere(0.86f), roundCyl(0.55f, 0.12f, 0.08f, 0.72f, 0.25f, 0f), roundCyl(0.55f, 0.12f, 0.08f, -0.72f, 0.25f, 0f), spike(0f, -0.1f, 0.65f, 0f, -0.7f, 0.95f, 0.25f, 0.12f)), SolidLibrary.eyes(0.32f, 0.25f, 0.82f, 0.07f)
        ),
        SolidDef("rhino", "Rhino", SolidCategory.ANIMALS, 1, true, 0xFFECEFF2.toInt(),
            smooth(0.2f, ellipsoid(0.88f, 0.82f, 0.96f), spike(0f, -0.05f, 0.7f, 0f, 0.5f, 1.15f, 0.22f, 0.06f), sphere(0.22f, 0.45f, 0.65f, 0f), sphere(0.22f, -0.45f, 0.65f, 0f)), SolidLibrary.eyes(0.32f, 0.22f, 0.8f, 0.07f)
        ),
        SolidDef("hippo", "Hippo", SolidCategory.ANIMALS, 0, true, 0xFFEAEAF2.toInt(),
            smooth(0.25f, sphere(0.85f), roundBox(0.48f, 0.38f, 0.55f, 0.2f, 0f, -0.2f, 0.62f), sphere(0.22f, 0.42f, 0.65f, 0f), sphere(0.22f, -0.42f, 0.65f, 0f)), SolidLibrary.eyes(0.28f, 0.35f, 0.8f, 0.07f) + listOf(Decor(DecorKind.PIP, 0.15f, -0.15f, 1f, 0.06f, INK), Decor(DecorKind.PIP, -0.15f, -0.15f, 1f, 0.06f, INK))
        ),
        SolidDef("giraffe", "Giraffe", SolidCategory.ANIMALS, 1, true, 0xFFFFF4D8.toInt(),
            smooth(0.22f, sphere(0.78f, 0f, -0.25f, 0f), capsule(0f, -0.2f, 0.2f, 0f, 0.65f, 0.45f, 0.35f), sphere(0.38f, 0f, 0.75f, 0.55f)), SolidLibrary.eyes(0.2f, 0.82f, 0.82f, 0.07f) + listOf(Decor(DecorKind.CONE, 0.12f, 1f, 0.5f, 0.05f, BROWN, 0.18f), Decor(DecorKind.CONE, -0.12f, 1f, 0.5f, 0.05f, BROWN, 0.18f))
        ),
        SolidDef("zebra", "Zebra", SolidCategory.ANIMALS, 1, true, 0xFFF4F6F8.toInt(),
            smooth(0.2f, sphere(0.86f), sphere(0.38f, 0f, -0.15f, 0.68f), spike(0.35f, 0.65f, 0f, 0.45f, 1.15f, 0f, 0.18f, 0.06f), spike(-0.35f, 0.65f, 0f, -0.45f, 1.15f, 0f, 0.18f, 0.06f)), SolidLibrary.eyes(0.28f, 0.22f, 0.85f, 0.08f) + listOf(Decor(DecorKind.PIP, 0.35f, 0.45f, 0.6f, 0.1f, INK), Decor(DecorKind.PIP, -0.35f, 0.45f, 0.6f, 0.1f, INK))
        ),
        SolidDef("horse", "Pony", SolidCategory.ANIMALS, 1, true, 0xFFFFEEDC.toInt(),
            smooth(0.22f, sphere(0.85f), sphere(0.4f, 0f, -0.15f, 0.65f), spike(0.32f, 0.65f, 0f, 0.42f, 1.15f, 0f, 0.18f, 0.06f), spike(-0.32f, 0.65f, 0f, -0.42f, 1.15f, 0f, 0.18f, 0.06f)), SolidLibrary.eyes(0.28f, 0.22f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.1f, 1f, 0.08f, PINK, 0.02f))
        ),
        SolidDef("deer", "Fawn", SolidCategory.ANIMALS, 2, true, 0xFFFFEAD8.toInt(),
            smooth(0.2f, sphere(0.85f), sphere(0.36f, 0f, -0.15f, 0.65f), spike(0.4f, 0.65f, 0f, 0.62f, 1.25f, 0f, 0.2f, 0.06f), spike(-0.4f, 0.65f, 0f, -0.62f, 1.25f, 0f, 0.2f, 0.06f)), SolidLibrary.eyes(0.28f, 0.2f, 0.85f, 0.08f) + listOf(Decor(DecorKind.CONE, 0.25f, 1f, 0f, 0.05f, BROWN, 0.35f), Decor(DecorKind.CONE, -0.25f, 1f, 0f, 0.05f, BROWN, 0.35f))
        ),
        SolidDef("sheep", "Fluffy Sheep", SolidCategory.ANIMALS, 0, true, 0xFFFFFFFA.toInt(),
            smooth(0.25f, Sdf.bumps(sphere(0.88f), 0.12f, Sdf.lobes(6)), sphere(0.38f, 0f, -0.1f, 0.65f)), SolidLibrary.eyes(0.22f, 0.18f, 0.9f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, -0.05f, 1f, 0.07f, PINK, 0.02f))
        ),
        SolidDef("goat", "Billy Goat", SolidCategory.ANIMALS, 1, true, 0xFFF8F6F2.toInt(),
            smooth(0.2f, sphere(0.85f), sphere(0.36f, 0f, -0.15f, 0.65f), spike(0f, -0.5f, 0.65f, 0f, -0.85f, 0.55f, 0.16f, 0.05f)), SolidLibrary.eyes(0.26f, 0.22f, 0.85f, 0.08f) + listOf(Decor(DecorKind.CONE, 0.25f, 0.85f, -0.2f, 0.06f, BROWN, 0.35f), Decor(DecorKind.CONE, -0.25f, 0.85f, -0.2f, 0.06f, BROWN, 0.35f))
        ),
        SolidDef("cow", "Spotted Cow", SolidCategory.ANIMALS, 1, true, 0xFFFAF8F5.toInt(),
            smooth(0.2f, sphere(0.85f), roundBox(0.45f, 0.3f, 0.45f, 0.16f, 0f, -0.18f, 0.65f), sphere(0.22f, 0.48f, 0.55f, 0f), sphere(0.22f, -0.48f, 0.55f, 0f)), SolidLibrary.eyes(0.26f, 0.28f, 0.85f, 0.08f) + listOf(Decor(DecorKind.CONE, 0.45f, 0.8f, 0.1f, 0.06f, GOLD, 0.22f), Decor(DecorKind.CONE, -0.45f, 0.8f, 0.1f, 0.06f, GOLD, 0.22f))
        ),
        SolidDef("llama", "Llama", SolidCategory.ANIMALS, 1, true, 0xFFFFF6ED.toInt(),
            smooth(0.22f, sphere(0.76f, 0f, -0.25f, 0f), capsule(0f, -0.2f, 0.1f, 0f, 0.62f, 0.35f, 0.34f), sphere(0.38f, 0f, 0.7f, 0.45f)), SolidLibrary.eyes(0.22f, 0.75f, 0.75f, 0.07f) + listOf(Decor(DecorKind.CONE, 0.2f, 1f, 0.3f, 0.06f, WHITE, 0.22f), Decor(DecorKind.CONE, -0.2f, 1f, 0.3f, 0.06f, WHITE, 0.22f))
        ),
        SolidDef("camel", "Camel", SolidCategory.ANIMALS, 1, true, 0xFFFFF0D6.toInt(),
            smooth(0.22f, ellipsoid(0.75f, 0.65f, 0.95f), sphere(0.42f, 0f, 0.58f, -0.4f), sphere(0.42f, 0f, 0.58f, 0.4f)), SolidLibrary.eyes(0.25f, 0.15f, 0.92f, 0.07f)
        ),
        SolidDef("kangaroo", "Kangaroo", SolidCategory.ANIMALS, 1, true, 0xFFFFEED6.toInt(),
            smooth(0.22f, sphere(0.78f, 0f, -0.2f, 0f), sphere(0.45f, 0f, 0.45f, 0.2f), spike(0.3f, 0.7f, 0.1f, 0.45f, 1.25f, 0f, 0.18f, 0.06f), spike(-0.3f, 0.7f, 0.1f, -0.45f, 1.25f, 0f, 0.18f, 0.06f)), SolidLibrary.eyes(0.22f, 0.55f, 0.75f, 0.07f)
        ),
        SolidDef("platypus", "Platypus", SolidCategory.ANIMALS, 1, true, 0xFFE8F2DC.toInt(),
            smooth(0.2f, ellipsoid(0.82f, 0.52f, 0.98f), roundBox(0.42f, 0.12f, 0.55f, 0.1f, 0f, -0.1f, 0.88f), roundBox(0.48f, 0.12f, 0.52f, 0.1f, 0f, -0.1f, -0.88f)), SolidLibrary.eyes(0.26f, 0.2f, 0.65f, 0.07f)
        ),
        SolidDef("beaver", "Beaver", SolidCategory.ANIMALS, 1, true, 0xFFFFECD8.toInt(),
            smooth(0.2f, sphere(0.85f), sphere(0.38f, 0f, -0.12f, 0.65f), roundBox(0.45f, 0.1f, 0.55f, 0.1f, 0f, -0.35f, -0.75f)), SolidLibrary.eyes(0.28f, 0.22f, 0.85f, 0.08f) + listOf(Decor(DecorKind.PIP, 0.08f, -0.22f, 1f, 0.06f, WHITE), Decor(DecorKind.PIP, -0.08f, -0.22f, 1f, 0.06f, WHITE))
        ),
        SolidDef("squirrel", "Squirrel", SolidCategory.ANIMALS, 1, true, 0xFFFFECD6.toInt(),
            smooth(0.2f, sphere(0.8f), sphere(0.36f, 0f, 0f, 0.65f), capsule(0f, -0.4f, -0.4f, 0f, 0.55f, -0.75f, 0.35f)), SolidLibrary.eyes(0.26f, 0.2f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.06f, 1f, 0.07f, INK, 0.02f))
        ),
        SolidDef("crab", "Crab", SolidCategory.ANIMALS, 1, true, 0xFFFFDCE0.toInt(),
            smooth(0.2f, ellipsoid(0.92f, 0.55f, 0.82f), sphere(0.35f, 0.65f, 0.35f, 0.45f), sphere(0.35f, -0.65f, 0.35f, 0.45f)), SolidLibrary.eyes(0.25f, 0.55f, 0.55f, 0.08f)
        ),
        SolidDef("lobster", "Lobster", SolidCategory.ANIMALS, 2, true, 0xFFFFD6DC.toInt(),
            smooth(0.2f, ellipsoid(0.65f, 0.52f, 0.95f), sphere(0.32f, 0.55f, 0.2f, 0.6f), sphere(0.32f, -0.55f, 0.2f, 0.6f), capsule(0f, -0.1f, -0.6f, 0f, -0.2f, -1.15f, 0.24f)), SolidLibrary.eyes(0.22f, 0.35f, 0.65f, 0.07f)
        ),
        SolidDef("shrimp", "Prawn", SolidCategory.ANIMALS, 1, true, 0xFFFFE0E2.toInt(),
            smooth(0.22f, capsule(0f, 0.35f, 0.3f, 0f, -0.45f, -0.3f, 0.44f), spike(0f, -0.45f, -0.3f, 0f, -0.85f, -0.6f, 0.32f, 0.08f)), SolidLibrary.eyes(0.26f, 0.42f, 0.55f, 0.07f)
        ),
        SolidDef("squid", "Squid", SolidCategory.ANIMALS, 2, true, 0xFFFFE6EC.toInt(),
            smooth(0.2f, roundCone(0.55f, 0.12f, 0.95f, y0 = -0.1f), sphere(0.55f, 0f, -0.2f, 0f), spike(0f, -0.4f, 0f, 0f, -1.05f, 0f, 0.32f, 0.1f)), SolidLibrary.eyes(0.36f, -0.15f, 0.55f, 0.09f)
        ),
        SolidDef("clam", "Clam Shell", SolidCategory.ANIMALS, 0, true, 0xFFF6F0FA.toInt(),
            Sdf.bumps(ellipsoid(0.95f, 0.58f, 0.85f), 0.06f, Sdf.lobes(6))
        ),
        SolidDef("oyster", "Pearl Oyster", SolidCategory.ANIMALS, 1, true, 0xFFEDEAF2.toInt(),
            smooth(0.18f, Sdf.bumps(ellipsoid(0.95f, 0.55f, 0.85f), 0.06f, Sdf.lobes(6)), sphere(0.25f, 0f, 0.18f, 0.25f)), listOf(Decor(DecorKind.BALL, 0f, 0.22f, 0.25f, 0.14f, WHITE, 0.02f))
        ),
        SolidDef("parrot", "Parrot", SolidCategory.ANIMALS, 1, true, 0xFFE2F6E8.toInt(),
            smooth(0.2f, sphere(0.85f), spike(0f, 0.1f, 0.65f, 0f, -0.25f, 1.15f, 0.28f, 0.06f), spike(0f, -0.4f, -0.5f, 0f, -1.05f, -0.7f, 0.22f, 0.06f)), SolidLibrary.eyes(0.28f, 0.32f, 0.72f, 0.07f) + listOf(Decor(DecorKind.CONE, 0f, 0.8f, 0f, 0.08f, RED, 0.3f))
        ),
        SolidDef("toucan", "Toucan", SolidCategory.ANIMALS, 1, true, 0xFFE8EEF8.toInt(),
            smooth(0.2f, sphere(0.85f), spike(0f, 0.15f, 0.5f, 0f, 0f, 1.35f, 0.35f, 0.12f)), SolidLibrary.eyes(0.3f, 0.35f, 0.62f, 0.08f) + listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.12f, INK))
        ),
        SolidDef("flamingo", "Flamingo", SolidCategory.ANIMALS, 1, true, 0xFFFFE2EA.toInt(),
            smooth(0.22f, sphere(0.72f, 0f, -0.2f, 0f), capsule(0f, -0.1f, 0.2f, 0f, 0.65f, 0.35f, 0.24f), sphere(0.35f, 0f, 0.75f, 0.42f)), SolidLibrary.eyes(0.18f, 0.82f, 0.65f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.65f, 0.85f, 0.08f, INK, 0.35f))
        ),
        SolidDef("peacock", "Peacock", SolidCategory.ANIMALS, 2, true, 0xFFE2F0F8.toInt(),
            smooth(0.2f, sphere(0.75f, 0f, -0.1f, 0.2f), roundCyl(0.95f, 0.14f, 0.12f, 0f, 0.1f, -0.4f)), SolidLibrary.eyes(0.22f, 0.25f, 0.88f, 0.07f) + listOf(Decor(DecorKind.PIP, 0.5f, 0.6f, -0.4f, 0.12f, SKYBLUE), Decor(DecorKind.PIP, -0.5f, 0.6f, -0.4f, 0.12f, SKYBLUE), Decor(DecorKind.PIP, 0f, 0.8f, -0.4f, 0.14f, GOLD))
        ),
        SolidDef("pelican", "Pelican", SolidCategory.ANIMALS, 1, true, 0xFFF4F6FA.toInt(),
            smooth(0.2f, sphere(0.8f), roundBox(0.35f, 0.35f, 0.65f, 0.14f, 0f, -0.18f, 0.82f)), SolidLibrary.eyes(0.26f, 0.32f, 0.75f, 0.07f)
        ),
        SolidDef("seagull", "Seagull", SolidCategory.ANIMALS, 1, true, 0xFFFAF8F5.toInt(),
            smooth(0.22f, ellipsoid(0.65f, 0.72f, 0.95f), spike(0f, 0.1f, 0.75f, 0f, 0.05f, 1.25f, 0.18f, 0.04f)), SolidLibrary.eyes(0.22f, 0.25f, 0.75f, 0.06f)
        ),
        SolidDef("pigeon", "Pigeon", SolidCategory.ANIMALS, 0, true, 0xFFEAE8F0.toInt(),
            smooth(0.3f, sphere(0.78f, 0f, -0.15f, 0f), sphere(0.48f, 0f, 0.52f, 0.2f)), SolidLibrary.eyes(0.18f, 0.62f, 0.68f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.48f, 0.85f, 0.06f, ORANGE, 0.22f))
        ),
        SolidDef("crow", "Crow", SolidCategory.ANIMALS, 1, true, 0xFFE2E4EA.toInt(),
            smooth(0.22f, sphere(0.78f, 0f, -0.15f, 0f), sphere(0.5f, 0f, 0.48f, 0.2f), spike(0f, 0.45f, 0.5f, 0f, 0.4f, 1.15f, 0.2f, 0.05f)), SolidLibrary.eyes(0.2f, 0.58f, 0.65f, 0.06f)
        ),
        SolidDef("sparrow", "Sparrow", SolidCategory.ANIMALS, 0, true, 0xFFF3ECE4.toInt(),
            smooth(0.35f, sphere(0.75f, 0f, -0.1f, 0f), sphere(0.45f, 0f, 0.45f, 0.2f)), SolidLibrary.eyes(0.16f, 0.55f, 0.65f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.42f, 0.8f, 0.06f, BROWN, 0.18f))
        ),
        SolidDef("woodpecker", "Woodpecker", SolidCategory.ANIMALS, 1, true, 0xFFFAF0E8.toInt(),
            smooth(0.2f, capsule(0f, -0.45f, 0f, 0f, 0.45f, 0f, 0.48f), spike(0f, 0.4f, 0.35f, 0f, 0.35f, 1.15f, 0.18f, 0.04f)), SolidLibrary.eyes(0.2f, 0.52f, 0.55f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.75f, -0.2f, 0.1f, RED, 0.25f))
        ),
        SolidDef("swan", "Swan", SolidCategory.ANIMALS, 1, true, 0xFFFFFFFA.toInt(),
            smooth(0.22f, ellipsoid(0.75f, 0.55f, 0.95f, 0f, -0.2f, 0f), capsule(0f, -0.1f, 0.4f, 0f, 0.72f, 0.25f, 0.22f), sphere(0.32f, 0f, 0.78f, 0.35f)), SolidLibrary.eyes(0.16f, 0.85f, 0.55f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.75f, 0.75f, 0.07f, ORANGE, 0.25f))
        ),
        SolidDef("eagle", "Eagle", SolidCategory.ANIMALS, 1, true, 0xFFF5EFE6.toInt(),
            smooth(0.2f, sphere(0.85f), spike(0f, 0.15f, 0.6f, 0f, -0.1f, 1.25f, 0.3f, 0.06f)), SolidLibrary.eyes(0.28f, 0.32f, 0.75f, 0.08f)
        ),
        SolidDef("bat", "Cave Bat", SolidCategory.ANIMALS, 2, true, 0xFFEDEAF2.toInt(),
            smooth(0.2f, sphere(0.75f), spike(0.35f, 0.55f, 0f, 0.48f, 1.15f, 0f, 0.2f, 0.05f), spike(-0.35f, 0.55f, 0f, -0.48f, 1.15f, 0f, 0.2f, 0.05f), roundBox(0.95f, 0.28f, 0.15f, 0.1f, 0f, 0f, -0.2f)), SolidLibrary.eyes(0.24f, 0.15f, 0.85f, 0.08f)
        ),
        SolidDef("snake", "Coiled Snake", SolidCategory.ANIMALS, 1, true, 0xFFE8F6DC.toInt(),
            smooth(0.22f, roundCyl(0.85f, 0.35f, 0.22f), sphere(0.42f, 0f, 0.42f, 0.45f)), SolidLibrary.eyes(0.18f, 0.55f, 0.82f, 0.07f)
        ),
        SolidDef("chameleon", "Chameleon", SolidCategory.ANIMALS, 2, true, 0xFFDCF8DC.toInt(),
            smooth(0.2f, sphere(0.78f), sphere(0.32f, 0.45f, 0.2f, 0.45f), sphere(0.32f, -0.45f, 0.2f, 0.45f), capsule(0f, -0.45f, -0.4f, 0f, -0.25f, -1.05f, 0.22f)), SolidLibrary.eyes(0.48f, 0.2f, 0.65f, 0.1f)
        ),
        SolidDef("gecko", "Gecko", SolidCategory.ANIMALS, 1, true, 0xFFE2F8E2.toInt(),
            smooth(0.22f, ellipsoid(0.75f, 0.45f, 0.95f), sphere(0.36f, 0f, 0.1f, 0.82f)), SolidLibrary.eyes(0.22f, 0.28f, 0.95f, 0.07f)
        ),
        SolidDef("crocodile", "Crocodile", SolidCategory.ANIMALS, 1, true, 0xFFDCF2DC.toInt(),
            smooth(0.2f, ellipsoid(0.75f, 0.48f, 1.05f), roundBox(0.35f, 0.25f, 0.65f, 0.12f, 0f, -0.1f, 0.85f)), SolidLibrary.eyes(0.24f, 0.25f, 0.68f, 0.07f)
        ),
        SolidDef("raptor", "Raptor Dino", SolidCategory.ANIMALS, 2, true, 0xFFE2F5E0.toInt(),
            smooth(0.2f, ellipsoid(0.65f, 0.58f, 0.88f, 0f, -0.1f, 0f), spike(0f, 0.15f, 0.5f, 0f, 0.65f, 0.85f, 0.28f, 0.16f), spike(0f, -0.2f, -0.6f, 0f, -0.15f, -1.25f, 0.25f, 0.06f)), SolidLibrary.eyes(0.18f, 0.72f, 0.82f, 0.07f)
        ),
        SolidDef("brontosaur", "Sauropod", SolidCategory.ANIMALS, 2, true, 0xFFE0F4E2.toInt(),
            smooth(0.22f, sphere(0.8f, 0f, -0.1f, -0.1f), capsule(0f, 0f, 0.4f, 0f, 0.85f, 0.6f, 0.28f), sphere(0.34f, 0f, 0.95f, 0.7f), spike(0f, -0.2f, -0.6f, 0f, 0f, -1.28f, 0.28f, 0.08f)), SolidLibrary.eyes(0.16f, 1.02f, 0.82f, 0.06f)
        ),
        SolidDef("triceratops", "Triceratops", SolidCategory.ANIMALS, 2, true, 0xFFDEF2E0.toInt(),
            smooth(0.2f, ellipsoid(0.85f, 0.75f, 0.95f), roundCyl(0.65f, 0.12f, 0.1f, 0f, 0.45f, 0.2f)), SolidLibrary.eyes(0.28f, 0.15f, 0.88f, 0.07f) + listOf(Decor(DecorKind.CONE, 0f, 0.15f, 1f, 0.08f, WHITE, 0.35f), Decor(DecorKind.CONE, 0.3f, 0.65f, 0.5f, 0.07f, WHITE, 0.38f), Decor(DecorKind.CONE, -0.3f, 0.65f, 0.5f, 0.07f, WHITE, 0.38f))
        ),
        SolidDef("stegosaur", "Stegosaur", SolidCategory.ANIMALS, 2, true, 0xFFE2F6DE.toInt(),
            smooth(0.2f, ellipsoid(0.82f, 0.65f, 1.02f), spike(0f, 0.5f, -0.3f, 0f, 0.95f, -0.3f, 0.2f, 0.05f), spike(0f, 0.55f, 0.2f, 0f, 1.05f, 0.2f, 0.22f, 0.05f)), SolidLibrary.eyes(0.22f, 0.05f, 0.95f, 0.07f)
        ),
        SolidDef("pterodactyl", "Pterodactyl", SolidCategory.ANIMALS, 2, true, 0xFFEBF6E4.toInt(),
            smooth(0.2f, sphere(0.72f), spike(0f, 0.2f, -0.2f, 0f, 0.65f, -0.85f, 0.22f, 0.06f), spike(0f, 0.05f, 0.5f, 0f, -0.1f, 1.25f, 0.22f, 0.05f)), SolidLibrary.eyes(0.22f, 0.22f, 0.7f, 0.06f)
        ),
        SolidDef("seahorse", "Seahorse", SolidCategory.ANIMALS, 2, true, 0xFFFFF6D8.toInt(),
            smooth(0.2f, capsule(0f, -0.2f, 0f, 0f, 0.55f, 0.1f, 0.38f), sphere(0.38f, 0f, 0.72f, 0.25f), spike(0f, -0.2f, 0f, 0f, -0.85f, -0.3f, 0.3f, 0.08f)), SolidLibrary.eyes(0.18f, 0.78f, 0.45f, 0.06f) + listOf(Decor(DecorKind.CONE, 0f, 0.65f, 0.85f, 0.06f, ORANGE, 0.28f))
        ),
        SolidDef("jellyfish", "Jellyfish", SolidCategory.ANIMALS, 1, true, 0xFFF3E8FC.toInt(),
            smooth(0.2f, Sdf.floor(sphere(0.92f), -0.1f), roundCone(0.72f, 0.35f, 0.65f, y0 = -0.7f)), SolidLibrary.eyes(0.26f, 0.15f, 0.88f, 0.08f)
        ),
        SolidDef("starfish", "Starfish", SolidCategory.ANIMALS, 0, false, 0xFFFFE6DC.toInt(),
            Sdf.puff(Sdf.star2(5, 0.5f, 1.08f), 0.36f, 0.26f), SolidLibrary.eyes(0.18f, 0.18f, 0.85f, 0.06f)
        ),
        SolidDef("stingray", "Stingray", SolidCategory.ANIMALS, 1, false, 0xFFE4F0F6.toInt(),
            smooth(0.2f, ellipsoid(1.05f, 0.28f, 0.85f), spike(0f, 0f, -0.6f, 0f, 0f, -1.35f, 0.12f, 0.04f)), SolidLibrary.eyes(0.25f, 0.22f, 0.45f, 0.07f)
        ),
        SolidDef("seal", "Harbor Seal", SolidCategory.ANIMALS, 0, true, 0xFFE8EEF4.toInt(),
            smooth(0.25f, ellipsoid(0.75f, 0.68f, 1.05f), sphere(0.45f, 0f, 0.25f, 0.65f)), SolidLibrary.eyes(0.22f, 0.38f, 0.82f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, 0.18f, 1f, 0.08f, INK, 0.02f))
        ),
        SolidDef("walrus", "Walrus", SolidCategory.ANIMALS, 1, true, 0xFFEAE8EE.toInt(),
            smooth(0.25f, ellipsoid(0.82f, 0.72f, 1.02f), sphere(0.48f, 0f, 0.2f, 0.65f)), SolidLibrary.eyes(0.24f, 0.35f, 0.82f, 0.07f) + listOf(Decor(DecorKind.CONE, 0.12f, -0.05f, 1f, 0.06f, WHITE, 0.38f), Decor(DecorKind.CONE, -0.12f, -0.05f, 1f, 0.06f, WHITE, 0.38f))
        ),
        SolidDef("sea_otter", "Sea Otter", SolidCategory.ANIMALS, 0, true, 0xFFEDE8E2.toInt(),
            smooth(0.25f, capsule(0f, -0.55f, 0f, 0f, 0.45f, 0f, 0.48f), sphere(0.44f, 0f, 0.58f, 0f)), SolidLibrary.eyes(0.22f, 0.65f, 0.82f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, 0.52f, 1f, 0.08f, INK, 0.02f))
        ),
        SolidDef("dolphin", "Dolphin", SolidCategory.ANIMALS, 1, false, 0xFFE2F0FA.toInt(),
            smooth(0.22f, ellipsoid(0.62f, 0.65f, 1.15f), spike(0f, 0.45f, 0f, 0f, 0.95f, -0.2f, 0.2f, 0.05f), spike(0f, 0f, -0.9f, 0f, 0f, -1.35f, 0.2f, 0.45f)), SolidLibrary.eyes(0.32f, 0.15f, 0.65f, 0.07f)
        ),
        SolidDef("shark", "Great Shark", SolidCategory.ANIMALS, 1, false, 0xFFE2EAF2.toInt(),
            smooth(0.22f, ellipsoid(0.65f, 0.68f, 1.15f), spike(0f, 0.45f, 0.1f, 0f, 1.05f, -0.15f, 0.22f, 0.05f), spike(0f, 0f, -0.9f, 0f, 0.35f, -1.35f, 0.22f, 0.06f)), SolidLibrary.eyes(0.35f, 0.15f, 0.65f, 0.08f)
        ),
        SolidDef("hammerhead", "Hammerhead", SolidCategory.ANIMALS, 2, false, 0xFFE0E8F0.toInt(),
            smooth(0.2f, ellipsoid(0.62f, 0.58f, 1.15f), roundBox(0.95f, 0.18f, 0.28f, 0.12f, 0f, 0f, 0.92f), spike(0f, 0.4f, 0f, 0f, 0.95f, -0.18f, 0.2f, 0.05f)), SolidLibrary.eyes(0.85f, 0f, 0.88f, 0.07f)
        ),
        SolidDef("manta_ray", "Manta Ray", SolidCategory.ANIMALS, 1, false, 0xFFE2EDF5.toInt(),
            smooth(0.2f, ellipsoid(1.15f, 0.25f, 0.85f), spike(0f, 0f, -0.65f, 0f, 0f, -1.35f, 0.1f, 0.03f)), SolidLibrary.eyes(0.35f, 0.18f, 0.5f, 0.07f)
        ),
        SolidDef("eel", "Moray Eel", SolidCategory.ANIMALS, 1, false, 0xFFE2F4E6.toInt(),
            smooth(0.25f, capsule(0f, 0f, -0.8f, 0f, 0f, 0.8f, 0.38f), sphere(0.42f, 0f, 0.05f, 0.82f)), SolidLibrary.eyes(0.22f, 0.18f, 0.95f, 0.07f)
        ),
        SolidDef("narwhal", "Narwhal", SolidCategory.ANIMALS, 1, false, 0xFFE2EEF8.toInt(),
            smooth(0.25f, ellipsoid(0.75f, 0.68f, 1.12f), spike(0f, 0.1f, 0.85f, 0f, 0.2f, 1.55f, 0.1f, 0.02f)), SolidLibrary.eyes(0.42f, 0.05f, 0.65f, 0.07f)
        ),
        SolidDef("orca", "Orca", SolidCategory.ANIMALS, 1, false, 0xFFEBF0F6.toInt(),
            smooth(0.22f, ellipsoid(0.72f, 0.68f, 1.15f), spike(0f, 0.45f, 0f, 0f, 1.08f, -0.1f, 0.22f, 0.06f)), SolidLibrary.eyes(0.42f, 0.12f, 0.65f, 0.08f) + listOf(Decor(DecorKind.PIP, 0.45f, 0.25f, 0.4f, 0.14f, WHITE), Decor(DecorKind.PIP, -0.45f, 0.25f, 0.4f, 0.14f, WHITE))
        ),
        SolidDef("butterfly", "Butterfly", SolidCategory.ANIMALS, 2, true, 0xFFFDE8F5.toInt(),
            smooth(0.2f, capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.22f), roundBox(0.95f, 0.65f, 0.12f, 0.1f)), SolidLibrary.eyes(0.12f, 0.55f, 0.85f, 0.05f)
        ),
        SolidDef("moth", "Luna Moth", SolidCategory.ANIMALS, 2, true, 0xFFEAF8EC.toInt(),
            smooth(0.2f, capsule(0f, -0.62f, 0f, 0f, 0.62f, 0f, 0.24f), roundBox(0.92f, 0.55f, 0.12f, 0.1f)), SolidLibrary.eyes(0.14f, 0.52f, 0.85f, 0.06f)
        ),
        SolidDef("dragonfly", "Dragonfly", SolidCategory.ANIMALS, 2, false, 0xFFE4F4FA.toInt(),
            smooth(0.2f, sphere(0.42f), capsule(0f, 0f, -0.75f, 0f, 0f, 0.65f, 0.25f), sphere(0.35f, 0f, 0f, 0.65f), roundBox(0.85f, 0.18f, 0.25f, 0.1f, 0f, 0.05f, 0.2f)), SolidLibrary.eyes(0.22f, 0.12f, 0.85f, 0.09f)
        ),
        SolidDef("caterpillar", "Caterpillar", SolidCategory.ANIMALS, 1, true, 0xFFE8F6DC.toInt(),
            smooth(0.2f, sphere(0.42f, 0f, 0f, 0.6f), sphere(0.42f, 0f, 0f, 0.2f), sphere(0.42f, 0f, 0f, -0.2f), sphere(0.42f, 0f, 0f, -0.6f)), SolidLibrary.eyes(0.22f, 0.15f, 0.95f, 0.07f)
        ),
        SolidDef("beetle", "Dynastid Beetle", SolidCategory.ANIMALS, 2, true, 0xFFE8E5EE.toInt(),
            smooth(0.18f, ellipsoid(0.82f, 0.55f, 0.95f), spike(0f, 0.1f, 0.75f, 0f, 0.65f, 1.25f, 0.15f, 0.05f)), SolidLibrary.eyes(0.28f, 0.15f, 0.82f, 0.07f)
        ),
        SolidDef("mantis", "Mantis", SolidCategory.ANIMALS, 2, true, 0xFFE2F6DA.toInt(),
            smooth(0.18f, capsule(0f, -0.65f, 0f, 0f, 0.45f, 0f, 0.28f), sphere(0.32f, 0f, 0.65f, 0.15f), spike(0.35f, 0.1f, 0.2f, 0.55f, 0.65f, 0.45f, 0.12f, 0.04f), spike(-0.35f, 0.1f, 0.2f, -0.55f, 0.65f, 0.45f, 0.12f, 0.04f)), SolidLibrary.eyes(0.22f, 0.78f, 0.55f, 0.08f)
        ),
        SolidDef("ant", "Worker Ant", SolidCategory.ANIMALS, 2, true, 0xFFEDEAE6.toInt(),
            smooth(0.18f, sphere(0.38f, 0f, 0f, 0.55f), sphere(0.28f, 0f, 0f, 0.05f), sphere(0.48f, 0f, 0f, -0.52f)), SolidLibrary.eyes(0.22f, 0.15f, 0.88f, 0.06f)
        ),
        SolidDef("firefly", "Firefly", SolidCategory.ANIMALS, 1, true, 0xFFFFF8D4.toInt(),
            smooth(0.2f, sphere(0.38f, 0f, 0.1f, 0.48f), sphere(0.32f, 0f, 0.05f, 0.05f), sphere(0.5f, 0f, -0.05f, -0.5f)), SolidLibrary.eyes(0.22f, 0.25f, 0.82f, 0.07f) + listOf(Decor(DecorKind.BALL, 0f, 0f, -1f, 0.2f, GOLD, 0.05f))
        ),
        SolidDef("spider", "Cute Spider", SolidCategory.ANIMALS, 1, true, 0xFFE8E5EE.toInt(),
            smooth(0.2f, sphere(0.55f, 0f, 0f, 0.35f), sphere(0.65f, 0f, 0f, -0.35f)), SolidLibrary.eyes(0.2f, 0.15f, 0.88f, 0.07f) + listOf(Decor(DecorKind.PIP, 0.1f, 0.32f, 0.85f, 0.05f, INK), Decor(DecorKind.PIP, -0.1f, 0.32f, 0.85f, 0.05f, INK))
        ),
        SolidDef("scorpion", "Scorpion", SolidCategory.ANIMALS, 2, true, 0xFFF3ECE4.toInt(),
            smooth(0.2f, ellipsoid(0.72f, 0.42f, 0.85f), spike(0f, 0f, -0.7f, 0f, 0.75f, -0.95f, 0.22f, 0.06f)), SolidLibrary.eyes(0.22f, 0.25f, 0.75f, 0.07f)
        ),
        SolidDef("axolotl", "Axolotl", SolidCategory.ANIMALS, 1, true, 0xFFFFE4EE.toInt(),
            smooth(0.22f, ellipsoid(0.85f, 0.65f, 0.95f), sphere(0.25f, 0.65f, 0.25f, 0f), sphere(0.25f, -0.65f, 0.25f, 0f)), SolidLibrary.eyes(0.32f, 0.18f, 0.85f, 0.08f) + listOf(Decor(DecorKind.BALL, 0f, -0.05f, 1f, 0.08f, PINK, 0.02f))
        ),
    )
}
