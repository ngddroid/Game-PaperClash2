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

internal object SolidLibraryThings {
    fun more(): List<SolidDef> = listOf(
        SolidDef("alarm_clock", "Alarm Clock", SolidCategory.THINGS, 1, true, 0xFFFFF2DC.toInt(),
            smooth(0.18f, roundCyl(0.85f, 0.45f, 0.2f), sphere(0.28f, 0.65f, 0.72f, 0f), sphere(0.28f, -0.65f, 0.72f, 0f)), listOf(Decor(DecorKind.RING, 0f, 0f, 1f, 0.08f, 0xFF3A4A7A.toInt(), 0.72f))
        ),
        SolidDef("wrist_watch", "Smart Watch", SolidCategory.THINGS, 0, false, 0xFFE8EEF4.toInt(),
            roundBox(0.72f, 0.72f, 0.42f, 0.22f), listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.32f, 0xFF26263A.toInt()))
        ),
        SolidDef("vintage_cam", "Camera", SolidCategory.THINGS, 1, true, 0xFFEDEFEF.toInt(),
            smooth(0.15f, roundBox(0.88f, 0.62f, 0.42f, 0.18f), roundCyl(0.42f, 0.32f, 0.1f, 0f, 0f, 0.35f)), listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.25f, SKYBLUE), Decor(DecorKind.BALL, 0.55f, 1f, 0f, 0.1f, RED, 0.05f))
        ),
        SolidDef("retro_phone", "Handset", SolidCategory.THINGS, 0, false, 0xFFF0F2F6.toInt(),
            roundBox(0.55f, 0.95f, 0.25f, 0.16f), listOf(Decor(DecorKind.PIP, 0f, 0.05f, 1f, 0.38f, 0xFF303848.toInt()))
        ),
        SolidDef("notebook_pc", "Laptop", SolidCategory.THINGS, 1, true, 0xFFE6EBF2.toInt(),
            smooth(0.2f, sphere(0.52f), roundBox(0.85f, 0.2f, 0.75f, 0.14f, 0f, -0.22f, 0.15f), roundBox(0.85f, 0.55f, 0.2f, 0.14f, 0f, 0.22f, -0.32f))
        ),
        SolidDef("boombox", "Boombox", SolidCategory.THINGS, 1, true, 0xFFE8ECEF.toInt(),
            smooth(0.15f, roundBox(0.92f, 0.58f, 0.45f, 0.18f), capsule(-0.55f, 0.7f, 0f, 0.55f, 0.7f, 0f, 0.12f)), listOf(Decor(DecorKind.PIP, 0.45f, 0f, 1f, 0.22f, INK), Decor(DecorKind.PIP, -0.45f, 0f, 1f, 0.22f, INK))
        ),
        SolidDef("gamepad", "Gamepad", SolidCategory.THINGS, 1, false, 0xFFEAEFF5.toInt(),
            smooth(0.2f, roundBox(0.82f, 0.45f, 0.35f, 0.22f), sphere(0.45f, 0.65f, -0.15f, 0f), sphere(0.45f, -0.65f, -0.15f, 0f)), listOf(Decor(DecorKind.BALL, 0.55f, 0.1f, 1f, 0.1f, RED, 0.02f), Decor(DecorKind.BALL, -0.55f, 0.1f, 1f, 0.12f, INK, 0.02f))
        ),
        SolidDef("headphones", "Headphones", SolidCategory.THINGS, 2, true, 0xFFF0F2F6.toInt(),
            smooth(0.25f, sphere(0.55f), roundCyl(0.42f, 0.25f, 0.15f, 0.72f, 0f, 0f), roundCyl(0.42f, 0.25f, 0.15f, -0.72f, 0f, 0f), capsule(0.72f, 0f, 0f, 0f, 0.85f, 0f, 0.22f), capsule(-0.72f, 0f, 0f, 0f, 0.85f, 0f, 0.22f))
        ),
        SolidDef("studio_mic", "Microphone", SolidCategory.THINGS, 1, true, 0xFFE8ECEE.toInt(),
            smooth(0.18f, roundCyl(0.45f, 0.55f, 0.2f, 0f, 0.25f, 0f), roundCone(0.55f, 0.15f, 0.55f, y0 = -0.65f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, INK, 0.48f))
        ),
        SolidDef("telescope", "Spyglass", SolidCategory.THINGS, 1, false, 0xFFFFF4DE.toInt(),
            smooth(0.15f, roundCone(0.35f, 0.65f, 1.25f, y0 = -0.65f), roundCyl(0.68f, 0.15f, 0.08f, 0f, 0.55f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, GOLD, 0.52f))
        ),
        SolidDef("compass_brass", "Brass Compass", SolidCategory.THINGS, 0, false, 0xFFFFF5D6.toInt(),
            roundCyl(0.92f, 0.32f, 0.22f), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.32f, RED), Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, GOLD, 0.08f))
        ),
        SolidDef("desk_fan", "Desk Fan", SolidCategory.THINGS, 2, true, 0xFFEAF4F6.toInt(),
            smooth(0.2f, sphere(0.55f), roundCyl(0.82f, 0.22f, 0.18f, 0f, 0.2f, 0f), roundCyl(0.65f, 0.25f, 0.15f, 0f, -0.45f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 0.25f, 1f, 0.15f, SKYBLUE, 0.02f))
        ),
        SolidDef("flashlight", "Torch", SolidCategory.THINGS, 1, false, 0xFFFFF6DA.toInt(),
            smooth(0.18f, roundCyl(0.38f, 0.65f, 0.12f, 0f, -0.2f, 0f), roundCone(0.38f, 0.72f, 0.45f, y0 = 0.35f)), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.45f, 0xFFFFFAB8.toInt()))
        ),
        SolidDef("wrench", "Spanner", SolidCategory.THINGS, 1, false, 0xFFEAEFF2.toInt(),
            smooth(0.2f, capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.26f), roundCyl(0.52f, 0.18f, 0.08f, 0f, 0.65f, 0f))
        ),
        SolidDef("hammer", "Hammer", SolidCategory.THINGS, 1, true, 0xFFF0EBE5.toInt(),
            smooth(0.18f, capsule(0f, -0.75f, 0f, 0f, 0.45f, 0f, 0.2f), roundBox(0.72f, 0.28f, 0.38f, 0.12f, 0f, 0.45f, 0f))
        ),
        SolidDef("screwdriver", "Screwdriver", SolidCategory.THINGS, 1, false, 0xFFFFF0E2.toInt(),
            smooth(0.2f, roundCyl(0.48f, 0.45f, 0.18f, 0f, -0.35f, 0f), capsule(0f, 0.1f, 0f, 0f, 0.85f, 0f, 0.14f))
        ),
        SolidDef("scissors", "Scissors", SolidCategory.THINGS, 2, false, 0xFFECEEF2.toInt(),
            smooth(0.2f, roundCyl(0.35f, 0.15f, 0.1f, 0.35f, -0.45f, 0f), roundCyl(0.35f, 0.15f, 0.1f, -0.35f, -0.45f, 0f), capsule(0f, -0.2f, 0f, 0.2f, 0.75f, 0f, 0.18f), capsule(0f, -0.2f, 0f, -0.2f, 0.75f, 0f, 0.18f))
        ),
        SolidDef("pliers", "Pliers", SolidCategory.THINGS, 1, false, 0xFFE8ECEF.toInt(),
            smooth(0.2f, capsule(-0.35f, -0.6f, 0f, 0f, 0.1f, 0f, 0.22f), capsule(0.35f, -0.6f, 0f, 0f, 0.1f, 0f, 0.22f), roundBox(0.38f, 0.35f, 0.25f, 0.12f, 0f, 0.45f, 0f))
        ),
        SolidDef("paintbrush", "Paintbrush", SolidCategory.THINGS, 1, true, 0xFFFFF3DE.toInt(),
            smooth(0.18f, capsule(0f, -0.75f, 0f, 0f, 0.1f, 0f, 0.16f), roundCone(0.28f, 0.42f, 0.65f, y0 = 0.1f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.14f, RED, 0.05f))
        ),
        SolidDef("pencil_toy", "Pencil", SolidCategory.THINGS, 1, true, 0xFFFFF6CA.toInt(),
            smooth(0.15f, roundCyl(0.42f, 0.65f, 0.12f, 0f, -0.15f, 0f), roundCone(0.42f, 0.08f, 0.45f, y0 = 0.5f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.08f, INK, 0.05f), Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, 0xFFC0C0C0.toInt(), 0.45f))
        ),
        SolidDef("eraser", "Chiseled Eraser", SolidCategory.THINGS, 0, false, 0xFFFFE8EF.toInt(),
            roundBox(0.85f, 0.42f, 0.65f, 0.22f)
        ),
        SolidDef("palette", "Art Palette", SolidCategory.THINGS, 1, false, 0xFFFFF5DE.toInt(),
            Sdf.carve(roundCyl(0.95f, 0.18f, 0.14f), 0.15f, sphere(0.25f, 0.55f, 0f, 0f)), listOf(Decor(DecorKind.BALL, 0.3f, 1f, 0.4f, 0.12f, RED, 0.02f), Decor(DecorKind.BALL, -0.3f, 1f, 0.4f, 0.12f, SKYBLUE, 0.02f), Decor(DecorKind.BALL, -0.4f, 1f, -0.2f, 0.12f, GOLD, 0.02f))
        ),
        SolidDef("book_stack", "Book Stack", SolidCategory.THINGS, 1, true, 0xFFF3ECE6.toInt(),
            smooth(0.14f, roundBox(0.85f, 0.22f, 0.72f, 0.12f, 0f, -0.42f, 0f), roundBox(0.78f, 0.22f, 0.68f, 0.12f, 0f, 0f, 0f), roundBox(0.72f, 0.22f, 0.62f, 0.12f, 0f, 0.42f, 0f))
        ),
        SolidDef("scroll", "Parchment Scroll", SolidCategory.THINGS, 1, false, 0xFFFFF5E0.toInt(),
            smooth(0.18f, roundCyl(0.68f, 0.78f, 0.2f), roundCyl(0.28f, 0.95f, 0.1f, 0.52f, 0f, 0f), roundCyl(0.28f, 0.95f, 0.1f, -0.52f, 0f, 0f))
        ),
        SolidDef("potion_flask", "Potion Flask", SolidCategory.THINGS, 1, true, 0xFFE8F6FA.toInt(),
            smooth(0.25f, sphere(0.75f, 0f, -0.15f, 0f), roundCyl(0.28f, 0.55f, 0.08f, 0f, 0.55f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.16f, BROWN, 0.12f))
        ),
        SolidDef("mason_jar", "Preserve Jar", SolidCategory.THINGS, 1, true, 0xFFF0F8F6.toInt(),
            smooth(0.15f, roundCyl(0.75f, 0.68f, 0.2f, 0f, -0.1f, 0f), roundCyl(0.62f, 0.16f, 0.08f, 0f, 0.65f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, GOLD, 0.65f))
        ),
        SolidDef("goblet", "Golden Goblet", SolidCategory.THINGS, 2, true, 0xFFFFF5CA.toInt(),
            smooth(0.18f, roundCone(0.45f, 0.75f, 0.55f, y0 = 0.15f), capsule(0f, -0.55f, 0f, 0f, 0.2f, 0f, 0.18f), roundCyl(0.65f, 0.15f, 0.1f, 0f, -0.65f, 0f))
        ),
        SolidDef("gold_medal", "Medallion", SolidCategory.THINGS, 1, true, 0xFFFFF6B8.toInt(),
            smooth(0.16f, roundCyl(0.85f, 0.22f, 0.15f, 0f, -0.2f, 0f), Sdf.puff(Sdf.triangle2(0.65f, 0.15f), 0.22f, 0.1f)), listOf(Decor(DecorKind.BALL, 0f, 0f, 1f, 0.16f, RED, 0.02f))
        ),
        SolidDef("snare_drum", "Snare Drum", SolidCategory.THINGS, 1, true, 0xFFFFF2E6.toInt(),
            roundCyl(0.92f, 0.52f, 0.18f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, RED, 0.94f))
        ),
        SolidDef("guitar_body", "Guitar", SolidCategory.THINGS, 2, true, 0xFFFFF0D6.toInt(),
            smooth(0.2f, sphere(0.68f, 0f, -0.35f, 0f), sphere(0.55f, 0f, 0.35f, 0f), capsule(0f, 0.55f, 0f, 0f, 1.15f, 0f, 0.14f)), listOf(Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.18f, INK))
        ),
        SolidDef("violin", "Violin", SolidCategory.THINGS, 2, true, 0xFFFFEED6.toInt(),
            smooth(0.18f, roundBox(0.65f, 0.45f, 0.28f, 0.16f, 0f, -0.3f, 0f), roundBox(0.55f, 0.38f, 0.28f, 0.16f, 0f, 0.3f, 0f), capsule(0f, 0.45f, 0f, 0f, 1.15f, 0f, 0.12f)), listOf(Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.15f, INK))
        ),
        SolidDef("grand_piano", "Piano", SolidCategory.THINGS, 2, true, 0xFFEDEEF2.toInt(),
            smooth(0.16f, roundBox(0.85f, 0.45f, 0.85f, 0.18f, 0f, 0f, 0f), roundCyl(0.65f, 0.45f, 0.18f, 0.25f, 0f, -0.25f)), listOf(Decor(DecorKind.PIP, 0f, 0.25f, 1f, 0.25f, INK))
        ),
        SolidDef("trumpet", "Brass Horn", SolidCategory.THINGS, 2, false, 0xFFFFF7BE.toInt(),
            smooth(0.18f, roundCone(0.22f, 0.85f, 0.85f, y0 = -0.1f), capsule(0f, -0.75f, 0f, 0f, 0.1f, 0f, 0.2f))
        ),
        SolidDef("flute", "Flute Tube", SolidCategory.THINGS, 1, false, 0xFFF3ECE6.toInt(),
            capsule(0f, -0.85f, 0f, 0f, 0.85f, 0f, 0.28f), listOf(Decor(DecorKind.PIP, 0f, 0.4f, 1f, 0.08f, INK), Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.08f, INK), Decor(DecorKind.PIP, 0f, -0.1f, 1f, 0.08f, INK), Decor(DecorKind.PIP, 0f, -0.35f, 1f, 0.08f, INK))
        ),
        SolidDef("harp", "Mini Harp", SolidCategory.THINGS, 2, true, 0xFFFFF5D6.toInt(),
            smooth(0.24f, sphere(0.55f), capsule(-0.55f, -0.65f, 0f, -0.55f, 0.65f, 0f, 0.24f), capsule(-0.55f, 0.65f, 0f, 0.55f, 0.1f, 0f, 0.22f), capsule(0.55f, 0.1f, 0f, -0.55f, -0.65f, 0f, 0.22f))
        ),
        SolidDef("accordion", "Accordion", SolidCategory.THINGS, 2, true, 0xFFFFEBE8.toInt(),
            smooth(0.16f, roundBox(0.85f, 0.65f, 0.48f, 0.18f), Sdf.bumps(roundBox(0.65f, 0.65f, 0.45f, 0.14f), 0.08f, Sdf.lobes(8)))
        ),
        SolidDef("saxophone", "Saxophone", SolidCategory.THINGS, 2, true, 0xFFFFF4B8.toInt(),
            smooth(0.2f, capsule(0f, 0.65f, 0f, 0f, -0.35f, 0f, 0.22f), capsule(0f, -0.35f, 0f, 0.45f, -0.35f, 0f, 0.22f), roundCone(0.22f, 0.65f, 0.55f, y0 = -0.35f, cx = 0.45f))
        ),
        SolidDef("maraca", "Maraca", SolidCategory.THINGS, 1, true, 0xFFFFECD4.toInt(),
            smooth(0.22f, sphere(0.68f, 0f, 0.35f, 0f), capsule(0f, -0.85f, 0f, 0f, 0.2f, 0f, 0.16f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, RED, 0.62f))
        ),
        SolidDef("tambourine", "Tambourine", SolidCategory.THINGS, 1, false, 0xFFFFF5E2.toInt(),
            roundCyl(0.92f, 0.28f, 0.18f), listOf(Decor(DecorKind.BALL, 0.9f, 0f, 0f, 0.12f, GOLD, 0.02f), Decor(DecorKind.BALL, -0.9f, 0f, 0f, 0.12f, GOLD, 0.02f), Decor(DecorKind.BALL, 0f, 0f, 0.9f, 0.12f, GOLD, 0.02f))
        ),
        SolidDef("bus", "City Bus", SolidCategory.THINGS, 1, true, 0xFFFFF6BE.toInt(),
            roundBox(0.62f, 0.58f, 0.98f, 0.22f), listOf(Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.25f, SKYBLUE), Decor(DecorKind.BALL, 0.65f, -0.35f, 0.6f, 0.16f, INK, 0f), Decor(DecorKind.BALL, -0.65f, -0.35f, 0.6f, 0.16f, INK, 0f))
        ),
        SolidDef("truck", "Cargo Truck", SolidCategory.THINGS, 1, true, 0xFFFFE8DC.toInt(),
            smooth(0.15f, roundBox(0.62f, 0.65f, 0.65f, 0.18f, 0f, 0.05f, -0.32f), roundBox(0.6f, 0.48f, 0.45f, 0.16f, 0f, -0.1f, 0.55f)), listOf(Decor(DecorKind.BALL, 0.65f, -0.35f, 0.55f, 0.16f, INK, 0f), Decor(DecorKind.BALL, -0.65f, -0.35f, 0.55f, 0.16f, INK, 0f))
        ),
        SolidDef("tractor", "Tractor", SolidCategory.THINGS, 2, true, 0xFFE8F6DC.toInt(),
            smooth(0.18f, roundBox(0.55f, 0.42f, 0.85f, 0.18f), sphere(0.42f, 0.65f, -0.15f, -0.4f), sphere(0.42f, -0.65f, -0.15f, -0.4f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0.25f, 0.06f, INK, 0.35f))
        ),
        SolidDef("motorcycle", "Scooter Bike", SolidCategory.THINGS, 2, true, 0xFFFFE8E4.toInt(),
            smooth(0.18f, roundBox(0.45f, 0.48f, 0.92f, 0.18f), roundCyl(0.38f, 0.15f, 0.1f, 0f, -0.35f, 0.65f), roundCyl(0.38f, 0.15f, 0.1f, 0f, -0.35f, -0.65f))
        ),
        SolidDef("bicycle", "Bicycle Toy", SolidCategory.THINGS, 2, true, 0xFFE8F4FA.toInt(),
            smooth(0.24f, sphere(0.55f), roundCyl(0.45f, 0.16f, 0.1f, 0f, -0.2f, 0.6f), roundCyl(0.45f, 0.16f, 0.1f, 0f, -0.2f, -0.6f), capsule(0f, -0.2f, -0.6f, 0f, 0.45f, 0.2f, 0.18f))
        ),
        SolidDef("helicopter", "Whirly Copter", SolidCategory.THINGS, 2, true, 0xFFFFF2D6.toInt(),
            smooth(0.2f, ellipsoid(0.72f, 0.62f, 0.95f), capsule(0f, 0.05f, -0.6f, 0f, 0.25f, -1.25f, 0.18f), capsule(0f, 0.65f, 0f, 0f, 0.85f, 0f, 0.1f)), listOf(Decor(DecorKind.PIP, 0f, 0.1f, 1f, 0.35f, SKYBLUE), Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, INK, 0.85f))
        ),
        SolidDef("submarine", "Yellow Sub", SolidCategory.THINGS, 1, true, 0xFFFFF6B8.toInt(),
            smooth(0.2f, capsule(0f, 0f, -0.75f, 0f, 0f, 0.75f, 0.48f), roundCone(0.32f, 0.22f, 0.45f, y0 = 0.45f)), listOf(Decor(DecorKind.BALL, 0.5f, 0.1f, 0.2f, 0.12f, SKYBLUE, 0.02f), Decor(DecorKind.BALL, -0.5f, 0.1f, 0.2f, 0.12f, SKYBLUE, 0.02f))
        ),
        SolidDef("train", "Steam Train", SolidCategory.THINGS, 2, true, 0xFFEDEAF2.toInt(),
            smooth(0.16f, roundCyl(0.45f, 0.85f, 0.18f, 0f, -0.05f, 0.15f), roundBox(0.62f, 0.62f, 0.55f, 0.16f, 0f, 0.15f, -0.55f), roundCone(0.18f, 0.28f, 0.45f, y0 = 0.45f, cz = 0.55f))
        ),
        SolidDef("airplane_toy", "Airliner", SolidCategory.THINGS, 2, true, 0xFFF2F6FA.toInt(),
            smooth(0.2f, capsule(0f, 0f, -0.85f, 0f, 0f, 0.85f, 0.38f), roundBox(1.15f, 0.08f, 0.35f, 0.08f, 0f, -0.05f, 0f), spike(0f, 0.25f, -0.65f, 0f, 0.75f, -0.85f, 0.22f, 0.06f)), listOf(Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.22f, SKYBLUE))
        ),
        SolidDef("sail_boat", "Sailboat", SolidCategory.THINGS, 2, true, 0xFFF0F6FA.toInt(),
            smooth(0.18f, Sdf.floor(ellipsoid(0.62f, 0.52f, 1.05f, 0f, -0.2f, 0f), -0.55f), Sdf.puff(Sdf.triangle2(0.95f, 0.15f), 0.12f, 0.08f))
        ),
        SolidDef("kayak", "Canoe Kayak", SolidCategory.THINGS, 1, true, 0xFFFFEBD8.toInt(),
            smooth(0.22f, sphere(0.52f), Sdf.floor(ellipsoid(0.65f, 0.55f, 0.98f, 0f, -0.1f, 0f), -0.28f))
        ),
        SolidDef("kick_scooter", "Kick Scooter", SolidCategory.THINGS, 2, true, 0xFFEBF6EC.toInt(),
            smooth(0.24f, sphere(0.55f), capsule(0f, -0.35f, -0.65f, 0f, -0.35f, 0.65f, 0.22f), capsule(0f, -0.35f, 0.55f, 0f, 0.75f, 0.55f, 0.16f), capsule(-0.35f, 0.75f, 0.55f, 0.35f, 0.75f, 0.55f, 0.14f))
        ),
        SolidDef("airship", "Blimp Airship", SolidCategory.THINGS, 1, true, 0xFFF0F5FA.toInt(),
            smooth(0.22f, ellipsoid(0.72f, 0.72f, 1.15f), roundBox(0.28f, 0.22f, 0.55f, 0.1f, 0f, -0.72f, 0f)), listOf(Decor(DecorKind.PIP, 0.5f, 0f, 0f, 0.18f, RED), Decor(DecorKind.PIP, -0.5f, 0f, 0f, 0.18f, RED))
        ),
        SolidDef("snow_sled", "Snow Sled", SolidCategory.THINGS, 1, true, 0xFFFFEAD8.toInt(),
            smooth(0.22f, sphere(0.52f), roundBox(0.75f, 0.28f, 0.95f, 0.18f, 0f, -0.1f, 0f), capsule(-0.35f, -0.35f, -0.85f, -0.35f, -0.35f, 0.85f, 0.15f), capsule(0.35f, -0.35f, -0.85f, 0.35f, -0.35f, 0.85f, 0.15f))
        ),
        SolidDef("skateboard", "Skateboard", SolidCategory.THINGS, 1, false, 0xFFFFF0D6.toInt(),
            smooth(0.2f, sphere(0.52f), roundBox(0.55f, 0.24f, 1.02f, 0.16f), sphere(0.22f, 0.3f, -0.2f, 0.6f), sphere(0.22f, -0.3f, -0.2f, 0.6f), sphere(0.22f, 0.3f, -0.2f, -0.6f), sphere(0.22f, -0.3f, -0.2f, -0.6f))
        ),
        SolidDef("roller_skate", "Roller Skate", SolidCategory.THINGS, 2, true, 0xFFFFE2EE.toInt(),
            smooth(0.18f, roundBox(0.55f, 0.55f, 0.85f, 0.2f), sphere(0.2f, 0.35f, -0.45f, 0.45f), sphere(0.2f, -0.35f, -0.45f, 0.45f), sphere(0.2f, 0.35f, -0.45f, -0.45f), sphere(0.2f, -0.35f, -0.45f, -0.45f))
        ),
        SolidDef("hot_rod", "Hot Rod Racer", SolidCategory.THINGS, 2, true, 0xFFFFE6E0.toInt(),
            smooth(0.16f, roundBox(0.58f, 0.28f, 1.05f, 0.18f), sphere(0.26f, 0.62f, -0.15f, -0.55f), sphere(0.26f, -0.62f, -0.15f, -0.55f)), listOf(Decor(DecorKind.BALL, 0f, 0.3f, -0.1f, 0.2f, WHITE, 0.05f))
        ),
        SolidDef("tent", "Camping Tent", SolidCategory.THINGS, 1, true, 0xFFEBF6DC.toInt(),
            smooth(0.15f, Sdf.puff(Sdf.triangle2(1.05f, 0.18f), 0.75f, 0.16f)), listOf(Decor(DecorKind.PIP, 0f, -0.1f, 1f, 0.25f, 0xFF4A5568.toInt()))
        ),
        SolidDef("castle_tower", "Castle Keep", SolidCategory.THINGS, 1, true, 0xFFEDEAF2.toInt(),
            smooth(0.16f, roundCyl(0.75f, 0.82f, 0.15f), roundCyl(0.88f, 0.18f, 0.12f, 0f, 0.72f, 0f)), listOf(Decor(DecorKind.PIP, 0f, 0.1f, 1f, 0.18f, INK))
        ),
        SolidDef("lighthouse", "Lighthouse", SolidCategory.THINGS, 1, true, 0xFFFFF2EC.toInt(),
            smooth(0.16f, roundCone(0.72f, 0.42f, 1.15f, y0 = -0.65f), roundCyl(0.48f, 0.22f, 0.1f, 0f, 0.62f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, RED, 0.6f))
        ),
        SolidDef("windmill", "Windmill", SolidCategory.THINGS, 2, true, 0xFFFFF4DE.toInt(),
            smooth(0.16f, roundCone(0.75f, 0.45f, 1.05f, y0 = -0.55f), roundCone(0.48f, 0.1f, 0.45f, y0 = 0.5f)), listOf(Decor(DecorKind.PIP, 0f, 0.25f, 1f, 0.12f, BROWN))
        ),
        SolidDef("arch_bridge", "Stone Bridge", SolidCategory.THINGS, 1, false, 0xFFF0EBE6.toInt(),
            smooth(0.25f, sphere(0.52f), Sdf.carve(roundBox(0.92f, 0.55f, 0.65f, 0.2f), 0.15f, roundCyl(0.45f, 0.8f, 0.1f, 0f, -0.55f, 0f)))
        ),
        SolidDef("pagoda", "Pagoda Shrine", SolidCategory.THINGS, 2, true, 0xFFFFF2D6.toInt(),
            smooth(0.14f, roundBox(0.85f, 0.15f, 0.85f, 0.12f, 0f, -0.45f, 0f), roundBox(0.72f, 0.15f, 0.72f, 0.12f, 0f, 0f, 0f), roundBox(0.55f, 0.15f, 0.55f, 0.12f, 0f, 0.45f, 0f), roundCyl(0.42f, 0.95f, 0.1f))
        ),
        SolidDef("igloo", "Snow Igloo", SolidCategory.THINGS, 0, true, 0xFFF6F8FD.toInt(),
            smooth(0.22f, sphere(0.55f), Sdf.floor(sphere(0.88f), -0.28f), roundBox(0.35f, 0.35f, 0.45f, 0.14f, 0f, -0.1f, 0.72f)), listOf(Decor(DecorKind.PIP, 0f, -0.1f, 1f, 0.18f, 0xFF3A4A7A.toInt()))
        ),
        SolidDef("red_barn", "Farm Barn", SolidCategory.THINGS, 1, true, 0xFFFFEAE6.toInt(),
            smooth(0.15f, roundBox(0.78f, 0.55f, 0.72f, 0.16f, 0f, -0.2f, 0f), Sdf.puff(Sdf.triangle2(0.92f, 0.18f), 0.68f, 0.14f)), listOf(Decor(DecorKind.PIP, 0f, -0.25f, 1f, 0.22f, WHITE))
        ),
        SolidDef("pyramid_stone", "Stone Pyramid", SolidCategory.THINGS, 1, true, 0xFFFFF6D8.toInt(),
            roundCone(0.95f, 0.1f, 1.15f, y0 = -0.55f)
        ),
        SolidDef("column_greek", "Greek Pillar", SolidCategory.THINGS, 1, true, 0xFFF8FAF6.toInt(),
            smooth(0.14f, Sdf.bumps(roundCyl(0.65f, 0.82f, 0.15f), 0.05f, Sdf.lobes(8)), roundBox(0.85f, 0.15f, 0.85f, 0.1f, 0f, 0.8f, 0f), roundBox(0.85f, 0.15f, 0.85f, 0.1f, 0f, -0.8f, 0f))
        ),
        SolidDef("beach_pail", "Beach Pail", SolidCategory.THINGS, 1, true, 0xFFFFEBE2.toInt(),
            smooth(0.16f, roundCone(0.55f, 0.82f, 0.85f, y0 = -0.45f), capsule(0f, 0.55f, 0f, 0f, 0.85f, 0f, 0.12f))
        ),
        SolidDef("rain_umbrella", "Umbrella", SolidCategory.THINGS, 1, true, 0xFFE6F4FA.toInt(),
            smooth(0.22f, Sdf.floor(sphere(0.92f), -0.25f), capsule(0f, -0.75f, 0f, 0f, 0.35f, 0f, 0.25f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.1f, GOLD, 0.02f))
        ),
        SolidDef("suitcase", "Suitcase", SolidCategory.THINGS, 0, false, 0xFFFFF0DC.toInt(),
            roundBox(0.85f, 0.65f, 0.38f, 0.18f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, BROWN, 0.35f))
        ),
        SolidDef("backpack", "Backpack", SolidCategory.THINGS, 1, true, 0xFFEBF2F6.toInt(),
            smooth(0.18f, roundBox(0.75f, 0.85f, 0.48f, 0.22f), roundBox(0.55f, 0.42f, 0.28f, 0.14f, 0f, -0.2f, 0.55f))
        ),
        SolidDef("handbag", "Handbag", SolidCategory.THINGS, 1, true, 0xFFFFEBF0.toInt(),
            smooth(0.18f, roundCone(0.78f, 0.55f, 0.72f, y0 = -0.45f), capsule(0f, 0.35f, 0f, 0f, 0.75f, 0f, 0.14f)), listOf(Decor(DecorKind.BALL, 0f, 0.28f, 1f, 0.1f, GOLD, 0.02f))
        ),
        SolidDef("sneaker", "Sneaker Shoe", SolidCategory.THINGS, 1, true, 0xFFF6F8FC.toInt(),
            smooth(0.18f, roundBox(0.52f, 0.32f, 0.95f, 0.18f, 0f, -0.2f, 0f), roundBox(0.48f, 0.42f, 0.45f, 0.18f, 0f, 0.15f, -0.25f)), listOf(Decor(DecorKind.PIP, 0f, 0.25f, 0.4f, 0.12f, RED))
        ),
        SolidDef("winter_boot", "Winter Boot", SolidCategory.THINGS, 1, true, 0xFFFFEEDC.toInt(),
            smooth(0.2f, roundBox(0.52f, 0.35f, 0.92f, 0.18f, 0f, -0.3f, 0f), roundCyl(0.48f, 0.55f, 0.16f, 0f, 0.2f, -0.2f))
        ),
        SolidDef("bow_tie", "Bow Tie", SolidCategory.THINGS, 1, false, 0xFFFFE0EB.toInt(),
            smooth(0.2f, sphere(0.35f), roundCone(0.25f, 0.65f, 0.55f, y0 = 0f, cx = 0.55f), roundCone(0.25f, 0.65f, 0.55f, y0 = 0f, cx = -0.55f))
        ),
        SolidDef("princess_tiara", "Princess Tiara", SolidCategory.THINGS, 2, true, 0xFFFFF6CA.toInt(),
            smooth(0.16f, roundCyl(0.85f, 0.25f, 0.15f), spike(0f, 0.2f, 0.75f, 0f, 0.85f, 0.75f, 0.18f, 0.06f), spike(0.45f, 0.2f, 0.65f, 0.55f, 0.65f, 0.65f, 0.15f, 0.05f), spike(-0.45f, 0.2f, 0.65f, -0.55f, 0.65f, 0.65f, 0.15f, 0.05f)), listOf(Decor(DecorKind.BALL, 0f, 0.88f, 0.75f, 0.12f, PINK, 0.04f))
        ),
        SolidDef("solitaire_ring", "Diamond Ring", SolidCategory.THINGS, 1, false, 0xFFFFF4D6.toInt(),
            smooth(0.18f, roundCyl(0.78f, 0.28f, 0.2f), octahedron(0.48f, 0.1f)), listOf(Decor(DecorKind.BALL, 0f, 0.85f, 0f, 0.16f, 0xFFE2F0FF.toInt(), 0.04f))
        ),
        SolidDef("eyeglasses", "Glasses", SolidCategory.THINGS, 1, false, 0xFFEDEAF4.toInt(),
            smooth(0.18f, roundCyl(0.42f, 0.15f, 0.1f, 0.45f, 0f, 0f), roundCyl(0.42f, 0.15f, 0.1f, -0.45f, 0f, 0f), capsule(-0.2f, 0f, 0f, 0.2f, 0f, 0f, 0.12f))
        ),
        SolidDef("padlock", "Padlock", SolidCategory.THINGS, 1, true, 0xFFFFF4D0.toInt(),
            smooth(0.18f, roundBox(0.72f, 0.58f, 0.38f, 0.18f, 0f, -0.2f, 0f), capsule(0.35f, 0.1f, 0f, 0.35f, 0.65f, 0f, 0.12f), capsule(-0.35f, 0.1f, 0f, -0.35f, 0.65f, 0f, 0.12f), capsule(-0.35f, 0.65f, 0f, 0.35f, 0.65f, 0f, 0.12f)), listOf(Decor(DecorKind.PIP, 0f, -0.2f, 1f, 0.12f, INK))
        ),
        SolidDef("skeleton_key", "Skeleton Key", SolidCategory.THINGS, 1, false, 0xFFFFF2D0.toInt(),
            smooth(0.18f, roundCyl(0.45f, 0.18f, 0.14f, 0f, 0.65f, 0f), capsule(0f, 0.65f, 0f, 0f, -0.75f, 0f, 0.16f), roundBox(0.28f, 0.22f, 0.15f, 0.08f, 0.22f, -0.6f, 0f))
        ),
        SolidDef("ship_anchor", "Ship Anchor", SolidCategory.THINGS, 2, true, 0xFFE8EEF4.toInt(),
            smooth(0.2f, capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.18f), capsule(-0.45f, 0.35f, 0f, 0.45f, 0.35f, 0f, 0.14f), spike(-0.65f, -0.2f, 0f, 0f, -0.75f, 0f, 0.18f, 0.08f), spike(0.65f, -0.2f, 0f, 0f, -0.75f, 0f, 0.18f, 0.08f))
        ),
        SolidDef("treasure_chest", "Chest Box", SolidCategory.THINGS, 1, true, 0xFFFFF0DA.toInt(),
            smooth(0.16f, roundBox(0.85f, 0.52f, 0.65f, 0.18f, 0f, -0.15f, 0f), roundCyl(0.65f, 0.35f, 0.16f, 0f, 0.25f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 0.1f, 1f, 0.12f, GOLD, 0.04f))
        ),
    )
}
