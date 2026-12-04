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

internal object SolidLibraryBasics {
    fun more(): List<SolidDef> = listOf(
        SolidDef("prism3", "Tri Prism", SolidCategory.BASICS, 0, false, 0xFFFFF2D9.toInt(),
            Sdf.puff(Sdf.triangle2(1.05f, 0.28f), 0.45f, 0.25f)
        ),
        SolidDef("prism5", "Penta Prism", SolidCategory.BASICS, 0, false, 0xFFEBF4FA.toInt(),
            Sdf.puff(Sdf.star2(5, 0.95f, 0.95f, 1.0f), 0.42f, 0.25f)
        ),
        SolidDef("prism6", "Hexa Prism", SolidCategory.BASICS, 0, false, 0xFFF0F4E8.toInt(),
            Sdf.puff(Sdf.star2(6, 0.95f, 0.95f, 1.0f), 0.42f, 0.25f)
        ),
        SolidDef("prism8", "Octa Prism", SolidCategory.BASICS, 0, false, 0xFFFDF0ED.toInt(),
            Sdf.puff(Sdf.star2(8, 0.95f, 0.95f, 1.0f), 0.42f, 0.25f)
        ),
        SolidDef("dodeca", "Dodeca Puff", SolidCategory.BASICS, 1, false, 0xFFEFE8FF.toInt(),
            Sdf.bumps(sphere(0.92f), 0.08f, Sdf.lobes(5))
        ),
        SolidDef("icosa", "Icosa Puff", SolidCategory.BASICS, 1, false, 0xFFE6F8F0.toInt(),
            Sdf.bumps(sphere(0.92f), 0.07f, Sdf.lobes(6))
        ),
        SolidDef("cross_pill", "Cross Capsule", SolidCategory.BASICS, 1, false, 0xFFFFF0F5.toInt(),
            smooth(0.25f, capsule(-0.65f, 0f, 0f, 0.65f, 0f, 0f, 0.45f), capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.45f))
        ),
        SolidDef("star6", "Six Star", SolidCategory.BASICS, 1, false, 0xFFFFF8D6.toInt(),
            Sdf.puff(Sdf.star2(6, 0.52f, 1.08f), 0.36f, 0.26f)
        ),
        SolidDef("star8", "Eight Star", SolidCategory.BASICS, 2, false, 0xFFFFF0D0.toInt(),
            Sdf.puff(Sdf.star2(8, 0.58f, 1.06f), 0.34f, 0.24f)
        ),
        SolidDef("star3", "Triskelion", SolidCategory.BASICS, 1, false, 0xFFEAF5FF.toInt(),
            Sdf.puff(Sdf.star2(3, 0.46f, 1.12f), 0.38f, 0.28f)
        ),
        SolidDef("star4", "Four Star", SolidCategory.BASICS, 1, false, 0xFFFFF5E6.toInt(),
            Sdf.puff(Sdf.star2(4, 0.48f, 1.08f), 0.38f, 0.26f)
        ),
        SolidDef("dumbbell", "Dumbbell", SolidCategory.BASICS, 1, false, 0xFFF2F4F8.toInt(),
            smooth(0.35f, sphere(0.6f, -0.45f, 0f, 0f), sphere(0.6f, 0.45f, 0f, 0f), capsule(-0.45f, 0f, 0f, 0.45f, 0f, 0f, 0.35f))
        ),
        SolidDef("tri_ball", "Tri Cluster", SolidCategory.BASICS, 1, false, 0xFFF8F0EB.toInt(),
            smooth(0.3f, sphere(0.55f, 0.42f, 0f, 0f), sphere(0.55f, -0.22f, 0.38f, 0f), sphere(0.55f, -0.22f, -0.38f, 0f))
        ),
        SolidDef("quad_ball", "Tetra Cluster", SolidCategory.BASICS, 1, false, 0xFFEBF6FF.toInt(),
            smooth(0.25f, sphere(0.48f, 0.38f, 0.28f, 0f), sphere(0.48f, -0.38f, 0.28f, 0f), sphere(0.48f, 0f, -0.38f, 0.28f), sphere(0.48f, 0f, -0.38f, -0.28f))
        ),
        SolidDef("pyramid5", "Pyramid Five", SolidCategory.BASICS, 1, true, 0xFFFFF7E2.toInt(),
            smooth(0.18f, roundCone(0.85f, 0.15f, 1.05f, y0 = -0.55f))
        ),
        SolidDef("cone_frustum", "Truncated Cone", SolidCategory.BASICS, 0, true, 0xFFF6F0E6.toInt(),
            roundCone(0.82f, 0.42f, 0.95f, y0 = -0.48f)
        ),
        SolidDef("double_cone", "Bi-Cone", SolidCategory.BASICS, 1, true, 0xFFE8F4F0.toInt(),
            smooth(0.2f, sphere(0.6f), spike(0f, 0f, 0f, 0f, 0.95f, 0f, 0.75f, 0.12f), spike(0f, 0f, 0f, 0f, -0.95f, 0f, 0.75f, 0.12f))
        ),
        SolidDef("pillow", "Pillow", SolidCategory.BASICS, 0, false, 0xFFFFF0F5.toInt(),
            roundBox(0.82f, 0.42f, 0.82f, 0.32f)
        ),
        SolidDef("coin_stack", "Coin Stack", SolidCategory.BASICS, 1, true, 0xFFFFF4D6.toInt(),
            roundCyl(0.92f, 0.58f, 0.16f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, GOLD, 0.94f))
        ),
        SolidDef("spool", "Thread Spool", SolidCategory.BASICS, 1, true, 0xFFF2EBE5.toInt(),
            Sdf.lathe(-0.82f, 0.82f, 0.08f) { y -> 0.48f + 0.36f * (y * y) }
        ),
        SolidDef("barrel_ribbed", "Ribbed Keg", SolidCategory.BASICS, 1, true, 0xFFFFF0DC.toInt(),
            Sdf.bumps(roundCyl(0.88f, 0.78f, 0.32f), 0.06f, Sdf.lobes(8))
        ),
        SolidDef("cog_wheel", "Gear Cog", SolidCategory.BASICS, 1, false, 0xFFE6ECEF.toInt(),
            Sdf.bumps(roundCyl(0.9f, 0.34f, 0.22f), 0.12f, Sdf.lobes(6))
        ),
        SolidDef("lens_convex", "Convex Lens", SolidCategory.BASICS, 0, false, 0xFFE6F4FF.toInt(),
            ellipsoid(1.02f, 0.44f, 1.02f)
        ),
        SolidDef("lens_concave", "Concave Lens", SolidCategory.BASICS, 1, false, 0xFFEDF6FF.toInt(),
            Sdf.lathe(-0.78f, 0.78f, 0.08f) { y -> 0.44f + 0.42f * (y * y) }
        ),
        SolidDef("obelisk", "Obelisk", SolidCategory.BASICS, 1, true, 0xFFF0EAE1.toInt(),
            roundCone(0.72f, 0.32f, 1.25f, y0 = -0.62f)
        ),
        SolidDef("stadium", "Stadium Pill", SolidCategory.BASICS, 0, false, 0xFFFFF6EE.toInt(),
            smooth(0.2f, roundCyl(0.62f, 0.28f, 0.18f, 0.32f, 0f, 0f), roundCyl(0.62f, 0.28f, 0.18f, -0.32f, 0f, 0f))
        ),
        SolidDef("tri_capsule", "Y-Node", SolidCategory.BASICS, 1, false, 0xFFF0F5FA.toInt(),
            smooth(0.25f, capsule(0f, 0f, 0f, 0f, 0.72f, 0f, 0.36f), capsule(0f, 0f, 0f, 0.62f, -0.42f, 0f, 0.36f), capsule(0f, 0f, 0f, -0.62f, -0.42f, 0f, 0.36f))
        ),
        SolidDef("shield_tile", "Heater Shield", SolidCategory.BASICS, 1, true, 0xFFFFF8EC.toInt(),
            smooth(0.2f, roundBox(0.68f, 0.48f, 0.28f, 0.18f, 0f, 0.2f, 0f), roundCone(0.68f, 0.14f, 0.68f, y0 = -0.68f))
        ),
        SolidDef("chevron", "Chevron", SolidCategory.BASICS, 1, true, 0xFFFFEBE8.toInt(),
            smooth(0.22f, capsule(-0.52f, -0.28f, 0f, 0f, 0.42f, 0f, 0.34f), capsule(0.52f, -0.28f, 0f, 0f, 0.42f, 0f, 0.34f))
        ),
        SolidDef("curved_tube", "Elbow Node", SolidCategory.BASICS, 1, false, 0xFFEBF2F7.toInt(),
            smooth(0.25f, capsule(0f, -0.55f, 0f, 0f, 0.1f, 0f, 0.38f), capsule(0f, 0.1f, 0f, 0.55f, 0.1f, 0f, 0.38f))
        ),
        SolidDef("clover3", "Trefoil Node", SolidCategory.BASICS, 1, false, 0xFFE8F6ED.toInt(),
            smooth(0.25f, sphere(0.48f, 0f, 0.38f, 0f), sphere(0.48f, 0.34f, -0.2f, 0f), sphere(0.48f, -0.34f, -0.2f, 0f))
        ),
        SolidDef("clover4", "Four Leaf", SolidCategory.BASICS, 1, false, 0xFFE2F8E8.toInt(),
            smooth(0.22f, sphere(0.44f, 0.32f, 0.32f, 0f), sphere(0.44f, -0.32f, 0.32f, 0f), sphere(0.44f, 0.32f, -0.32f, 0f), sphere(0.44f, -0.32f, -0.32f, 0f))
        ),
        SolidDef("egg_flat", "Flat Oval", SolidCategory.BASICS, 0, false, 0xFFFFF8EA.toInt(),
            ellipsoid(0.96f, 0.62f, 0.96f)
        ),
        SolidDef("pebble_round", "River Pebble", SolidCategory.BASICS, 0, false, 0xFFF2ECE6.toInt(),
            smooth(0.3f, ellipsoid(0.92f, 0.54f, 0.82f), sphere(0.58f, 0.12f, 0.08f, 0f))
        ),
        SolidDef("lobed_ball4", "Four Lobe", SolidCategory.BASICS, 1, false, 0xFFF4EEF8.toInt(),
            Sdf.bumps(sphere(0.88f), 0.12f, Sdf.lobes(4))
        ),
        SolidDef("lobed_ball6", "Six Lobe", SolidCategory.BASICS, 1, false, 0xFFF6F8ED.toInt(),
            Sdf.bumps(sphere(0.88f), 0.1f, Sdf.lobes(6))
        ),
        SolidDef("lobed_ball8", "Eight Lobe", SolidCategory.BASICS, 1, false, 0xFFEDF8F5.toInt(),
            Sdf.bumps(sphere(0.88f), 0.09f, Sdf.lobes(8))
        ),
        SolidDef("gem_emerald", "Emerald Cut", SolidCategory.BASICS, 1, false, 0xFFE8F8F0.toInt(),
            roundBox(0.88f, 0.52f, 0.68f, 0.24f)
        ),
        SolidDef("gem_diamond", "Diamond Cut", SolidCategory.BASICS, 1, true, 0xFFE8F2FF.toInt(),
            smooth(0.18f, roundCone(0.82f, 0.15f, 0.85f, y0 = -0.7f), roundCyl(0.82f, 0.22f, 0.1f, 0f, 0.1f, 0f), sphere(0.55f))
        ),
        SolidDef("spiral_column", "Twist Column", SolidCategory.BASICS, 1, true, 0xFFFFF3E6.toInt(),
            Sdf.lathe(-0.82f, 0.82f, 0.08f) { y -> 0.62f + 0.12f * kotlin.math.sin(y * 4f) }
        ),
        SolidDef("dome_pedestal", "Base Dome", SolidCategory.BASICS, 1, true, 0xFFF0F4E8.toInt(),
            smooth(0.18f, Sdf.floor(sphere(0.85f), -0.25f), roundCyl(0.92f, 0.25f, 0.14f, 0f, -0.38f, 0f))
        ),
        SolidDef("wedge_round", "Wedge Block", SolidCategory.BASICS, 0, false, 0xFFF5EFEB.toInt(),
            smooth(0.2f, roundBox(0.68f, 0.28f, 0.78f, 0.18f), spike(0f, -0.28f, 0.68f, 0f, 0.38f, -0.58f, 0.38f, 0.14f))
        ),
        SolidDef("notch_cube", "Notch Cube", SolidCategory.BASICS, 1, false, 0xFFF2F0EB.toInt(),
            Sdf.carve(roundBox(0.74f, 0.74f, 0.74f, 0.22f), 0.15f, sphere(0.35f, 0.75f, 0.75f, 0.75f))
        ),
        SolidDef("waist_cube", "Waisted Cube", SolidCategory.BASICS, 1, false, 0xFFFFF1F5.toInt(),
            smooth(0.2f, roundBox(0.75f, 0.25f, 0.75f, 0.18f, 0f, 0.48f, 0f), roundBox(0.75f, 0.25f, 0.75f, 0.18f, 0f, -0.48f, 0f), roundCyl(0.52f, 0.45f, 0.15f))
        ),
        SolidDef("double_drop", "Double Drop", SolidCategory.BASICS, 1, true, 0xFFE2F0FF.toInt(),
            smooth(0.35f, sphere(0.65f, 0f, 0f, 0f), roundCone(0.5f, 0.06f, 0.6f, y0 = 0.25f), roundCone(0.5f, 0.06f, -0.6f, y0 = -0.25f))
        ),
        SolidDef("faceted_ball", "Facet Ball", SolidCategory.BASICS, 1, false, 0xFFF4F6F0.toInt(),
            smooth(0.12f, sphere(0.86f), roundBox(0.7f, 0.7f, 0.7f, 0.18f))
        ),
        SolidDef("egg_pointed", "Pointed Egg", SolidCategory.BASICS, 0, true, 0xFFFFF7EB.toInt(),
            smooth(0.42f, sphere(0.76f, 0f, -0.22f, 0f), roundCone(0.5f, 0.12f, 0.7f, y0 = 0.1f))
        ),
        SolidDef("disc_puffy", "Puffy Disc", SolidCategory.BASICS, 0, false, 0xFFF6F0FA.toInt(),
            roundCyl(0.96f, 0.26f, 0.24f)
        ),
        SolidDef("lozenge_puff", "Lozenge Puff", SolidCategory.BASICS, 0, false, 0xFFFFF0EE.toInt(),
            smooth(0.25f, capsule(-0.45f, 0f, 0f, 0.45f, 0f, 0f, 0.52f), capsule(0f, 0f, -0.2f, 0f, 0f, 0.2f, 0.52f))
        ),
        SolidDef("t_capsule", "T-Capsule", SolidCategory.BASICS, 1, false, 0xFFEBF6FA.toInt(),
            smooth(0.24f, capsule(-0.6f, 0.25f, 0f, 0.6f, 0.25f, 0f, 0.36f), capsule(0f, 0.25f, 0f, 0f, -0.65f, 0f, 0.36f))
        ),
        SolidDef("hex_pill", "Hex Capsule", SolidCategory.BASICS, 1, false, 0xFFF8F4E6.toInt(),
            Sdf.bumps(capsule(-0.5f, 0f, 0f, 0.5f, 0f, 0f, 0.55f), 0.06f, Sdf.lobes(6))
        ),
        SolidDef("cube_fluted", "Fluted Cube", SolidCategory.BASICS, 1, false, 0xFFFFF6F0.toInt(),
            Sdf.bumps(roundBox(0.72f, 0.72f, 0.72f, 0.26f), 0.05f, Sdf.lobes(4))
        ),
        SolidDef("sphere_ring", "Radian Sphere", SolidCategory.BASICS, 1, false, 0xFFEEF6FF.toInt(),
            sphere(0.88f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.14f, SKYBLUE, 1.35f))
        ),
        SolidDef("tetra_round", "Round Tetra", SolidCategory.BASICS, 0, false, 0xFFFFF5D8.toInt(),
            Sdf.tetra(0.55f, 0.32f)
        ),
        SolidDef("oval_ring", "Oval Ring Toy", SolidCategory.BASICS, 1, false, 0xFFFCEEF0.toInt(),
            smooth(0.18f, roundCyl(0.9f, 0.3f, 0.22f), sphere(0.55f))
        ),
        SolidDef("capsule_tri", "Delta Node", SolidCategory.BASICS, 1, false, 0xFFEDF4F8.toInt(),
            smooth(0.24f, capsule(-0.5f, -0.3f, 0f, 0.5f, -0.3f, 0f, 0.34f), capsule(0.5f, -0.3f, 0f, 0f, 0.55f, 0f, 0.34f), capsule(0f, 0.55f, 0f, -0.5f, -0.3f, 0f, 0.34f))
        ),
        SolidDef("spindle", "Spindle", SolidCategory.BASICS, 1, true, 0xFFFFF2E2.toInt(),
            smooth(0.35f, sphere(0.78f), spike(0f, 0.4f, 0f, 0f, 1.18f, 0f, 0.45f, 0.08f), spike(0f, -0.4f, 0f, 0f, -1.18f, 0f, 0.45f, 0.08f))
        ),
        SolidDef("step_pyramid", "Step Ziggurat", SolidCategory.BASICS, 2, true, 0xFFFFF4DC.toInt(),
            smooth(0.14f, roundBox(0.88f, 0.25f, 0.88f, 0.12f, 0f, -0.5f, 0f), roundBox(0.68f, 0.25f, 0.68f, 0.12f, 0f, 0f, 0f), roundBox(0.48f, 0.25f, 0.48f, 0.12f, 0f, 0.5f, 0f))
        ),
        SolidDef("gear_four", "Cross Cog", SolidCategory.BASICS, 1, false, 0xFFEBF0F4.toInt(),
            Sdf.bumps(roundCyl(0.88f, 0.32f, 0.2f), 0.14f, Sdf.lobes(4))
        ),
        SolidDef("torus_knot", "Torus Knot", SolidCategory.BASICS, 2, false, 0xFFF3EAF8.toInt(),
            Sdf.bumps(sphere(0.84f), 0.18f) { x, y, z -> kotlin.math.sin(x * 3.5f) * kotlin.math.cos(y * 3.5f) }
        ),
        SolidDef("bead_stack", "Bead Trio", SolidCategory.BASICS, 1, true, 0xFFFFF0EC.toInt(),
            smooth(0.18f, sphere(0.44f, 0f, -0.52f, 0f), sphere(0.5f, 0f, 0f, 0f), sphere(0.44f, 0f, 0.52f, 0f))
        ),
        SolidDef("pillow_round", "Round Cushion", SolidCategory.BASICS, 0, false, 0xFFF8EFF4.toInt(),
            smooth(0.25f, ellipsoid(0.94f, 0.42f, 0.94f), roundCyl(0.85f, 0.35f, 0.2f))
        ),
        SolidDef("cushion_square", "Square Cushion", SolidCategory.BASICS, 0, false, 0xFFFFF4EB.toInt(),
            roundBox(0.76f, 0.38f, 0.76f, 0.28f)
        ),
        SolidDef("capsule_quad", "Quad Capsule", SolidCategory.BASICS, 1, false, 0xFFEBF4FA.toInt(),
            smooth(0.2f, capsule(-0.65f, 0f, 0f, 0.65f, 0f, 0f, 0.38f), capsule(0f, 0f, -0.65f, 0f, 0f, 0.65f, 0.38f))
        ),
        SolidDef("tri_prism_round", "Round Prism", SolidCategory.BASICS, 0, false, 0xFFF2F8EE.toInt(),
            Sdf.puff(Sdf.triangle2(0.98f, 0.32f), 0.42f, 0.28f)
        ),
        SolidDef("heart_cushion", "Heart Cushion", SolidCategory.BASICS, 1, true, 0xFFFFEBF2.toInt(),
            Sdf.puff(Sdf.heart2(), 0.46f, 0.34f)
        ),
        SolidDef("star_puffy_thick", "Puffy Star Five", SolidCategory.BASICS, 1, false, 0xFFFFF8D0.toInt(),
            Sdf.puff(Sdf.star2(5, 0.54f, 1.05f), 0.44f, 0.32f)
        ),
        SolidDef("shield_round", "Buckler", SolidCategory.BASICS, 1, false, 0xFFEBF6FA.toInt(),
            smooth(0.2f, roundCyl(0.95f, 0.2f, 0.16f), sphere(0.48f, 0f, 0.15f, 0f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.15f, GOLD, 0.05f))
        ),
        SolidDef("gem_pear", "Pear Gem", SolidCategory.BASICS, 1, true, 0xFFE6F2FA.toInt(),
            smooth(0.35f, octahedron(0.95f, 0.15f), sphere(0.55f, 0f, -0.35f, 0f))
        ),
        SolidDef("cone_ribbed", "Ribbed Cone", SolidCategory.BASICS, 1, true, 0xFFFFF5E2.toInt(),
            Sdf.bumps(roundCone(0.85f, 0.15f, 1.05f, y0 = -0.55f), 0.06f, Sdf.lobes(6))
        ),
        SolidDef("cylinder_grooved", "Grooved Column", SolidCategory.BASICS, 1, true, 0xFFF3EEE6.toInt(),
            Sdf.bumps(roundCyl(0.82f, 0.82f, 0.25f), 0.05f, Sdf.lobes(8))
        ),
        SolidDef("double_disc", "Double Disc", SolidCategory.BASICS, 1, false, 0xFFFBF0F5.toInt(),
            smooth(0.18f, roundCyl(0.9f, 0.18f, 0.14f, 0f, 0.35f, 0f), roundCyl(0.9f, 0.18f, 0.14f, 0f, -0.35f, 0f), roundCyl(0.45f, 0.35f, 0.1f))
        ),
        SolidDef("cross_notch", "Notched Cross", SolidCategory.BASICS, 1, false, 0xFFFFF2EC.toInt(),
            smooth(0.18f, roundBox(0.85f, 0.35f, 0.42f, 0.18f), roundBox(0.42f, 0.35f, 0.85f, 0.18f))
        ),
        SolidDef("ring_bead", "Beaded Ring", SolidCategory.BASICS, 1, false, 0xFFEEF5FA.toInt(),
            smooth(0.22f, roundCyl(0.85f, 0.28f, 0.2f), sphere(0.6f)), listOf(Decor(DecorKind.PIP, 0.8f, 0f, 0f, 0.14f, SKYBLUE), Decor(DecorKind.PIP, -0.8f, 0f, 0f, 0.14f, SKYBLUE))
        ),
        SolidDef("faceted_cone", "Facet Cone", SolidCategory.BASICS, 1, true, 0xFFFFF8E6.toInt(),
            smooth(0.15f, roundCone(0.82f, 0.18f, 0.98f, y0 = -0.5f), octahedron(0.85f, 0.15f))
        ),
        SolidDef("penta_ball", "Five Lobe Ball", SolidCategory.BASICS, 1, false, 0xFFF3F8EA.toInt(),
            Sdf.bumps(sphere(0.88f), 0.11f, Sdf.lobes(5))
        ),
        SolidDef("hepta_ball", "Seven Lobe Ball", SolidCategory.BASICS, 1, false, 0xFFEBF7F2.toInt(),
            Sdf.bumps(sphere(0.88f), 0.09f, Sdf.lobes(7))
        ),
        SolidDef("box_carved", "Carved Box", SolidCategory.BASICS, 1, false, 0xFFFFF4EE.toInt(),
            Sdf.carve(roundBox(0.76f, 0.76f, 0.76f, 0.24f), 0.2f, sphere(0.45f, 0f, 0.95f, 0f), sphere(0.45f, 0f, -0.95f, 0f))
        ),
        SolidDef("capsule_cone", "Cone Capsule", SolidCategory.BASICS, 1, true, 0xFFFFF6DF.toInt(),
            smooth(0.25f, capsule(0f, -0.55f, 0f, 0f, 0.2f, 0f, 0.42f), roundCone(0.42f, 0.1f, 0.55f, y0 = 0.2f))
        ),
        SolidDef("egg_wavy", "Wavy Egg", SolidCategory.BASICS, 1, true, 0xFFFFF8EC.toInt(),
            Sdf.bumps(smooth(0.45f, sphere(0.76f, 0f, -0.15f, 0f), sphere(0.55f, 0f, 0.42f, 0f)), 0.06f, Sdf.lobes(6))
        ),
        SolidDef("round_jack", "Toy Jack", SolidCategory.BASICS, 2, false, 0xFFFFF0F5.toInt(),
            smooth(0.22f, capsule(-0.65f, 0f, 0f, 0.65f, 0f, 0f, 0.28f), capsule(0f, -0.65f, 0f, 0f, 0.65f, 0f, 0.28f), capsule(0f, 0f, -0.65f, 0f, 0f, 0.65f, 0.28f), sphere(0.38f))
        ),
    )
}
