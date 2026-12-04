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

internal object SolidLibrarySky {
    fun more(): List<SolidDef> = listOf(
        SolidDef("jupiter", "Banded Jupiter", SolidCategory.SKY, 0, false, 0xFFFFF0DA.toInt(),
            ellipsoid(1.02f, 0.95f, 1.02f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.05f, 0xFFE0C49C.toInt(), 1.03f), Decor(DecorKind.PIP, 0.6f, -0.2f, 0.5f, 0.16f, RED))
        ),
        SolidDef("saturn", "Ringed Saturn", SolidCategory.SKY, 1, false, 0xFFFFF2DC.toInt(),
            ellipsoid(0.98f, 0.86f, 0.98f), listOf(Decor(DecorKind.RING, 0.35f, 0.92f, 0.15f, 0.22f, 0xFFE0C8A4.toInt(), 1.65f))
        ),
        SolidDef("mars", "Red Planet", SolidCategory.SKY, 0, false, 0xFFFFE4DC.toInt(),
            Sdf.bumps(sphere(0.94f), 0.05f, Sdf.lobes(4)), listOf(Decor(DecorKind.PIP, 0f, 1f, 0f, 0.18f, WHITE))
        ),
        SolidDef("venus", "Swirl Venus", SolidCategory.SKY, 0, false, 0xFFFFF6D8.toInt(),
            sphere(0.96f), listOf(Decor(DecorKind.RING, 0.2f, 0.9f, 0.1f, 0.06f, 0xFFEAD498.toInt(), 0.98f))
        ),
        SolidDef("neptune", "Azure Neptune", SolidCategory.SKY, 0, false, 0xFFE0EEFF.toInt(),
            sphere(0.96f), listOf(Decor(DecorKind.PIP, 0.5f, 0.2f, 0.6f, 0.14f, 0xFF2A4A8A.toInt()))
        ),
        SolidDef("uranus", "Aquamarine Orb", SolidCategory.SKY, 1, false, 0xFFE2F8F6.toInt(),
            sphere(0.95f), listOf(Decor(DecorKind.RING, 1f, 0.1f, 0.1f, 0.12f, 0xFFC8ECE8.toInt(), 1.55f))
        ),
        SolidDef("pluto", "Dwarf Pluto", SolidCategory.SKY, 0, false, 0xFFF0ECE8.toInt(),
            sphere(0.88f), listOf(Decor(DecorKind.PIP, 0.2f, -0.2f, 0.8f, 0.22f, WHITE))
        ),
        SolidDef("solar_eclipse", "Corona Eclipse", SolidCategory.SKY, 1, false, 0xFFEDEAF2.toInt(),
            sphere(0.9f), listOf(Decor(DecorKind.RING, 0f, 0f, 1f, 0.14f, GOLD, 1.35f))
        ),
        SolidDef("red_giant", "Red Giant", SolidCategory.SKY, 0, false, 0xFFFFE0D6.toInt(),
            sphere(1.08f)
        ),
        SolidDef("white_dwarf", "White Dwarf", SolidCategory.SKY, 0, false, 0xFFF4F6FF.toInt(),
            sphere(0.82f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, SKYBLUE, 1.25f))
        ),
        SolidDef("neutron_star", "Neutron Star", SolidCategory.SKY, 2, false, 0xFFE8F2FF.toInt(),
            smooth(0.2f, sphere(0.72f), spike(0f, 0.6f, 0f, 0f, 1.35f, 0f, 0.25f, 0.04f), spike(0f, -0.6f, 0f, 0f, -1.35f, 0f, 0.25f, 0.04f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.15f, SKYBLUE, 1.45f))
        ),
        SolidDef("black_hole", "Accretion Void", SolidCategory.SKY, 1, false, 0xFFEAEAF0.toInt(),
            sphere(0.85f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.25f, GOLD, 1.65f), Decor(DecorKind.RING, 0f, 1f, 0f, 0.12f, RED, 1.35f))
        ),
        SolidDef("quasar", "Quasar", SolidCategory.SKY, 2, false, 0xFFEBF4FF.toInt(),
            smooth(0.2f, sphere(0.78f), spike(0f, 0.55f, 0f, 0f, 1.35f, 0f, 0.35f, 0.05f), spike(0f, -0.55f, 0f, 0f, -1.35f, 0f, 0.35f, 0.05f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.18f, PINK, 1.55f))
        ),
        SolidDef("spiral_galaxy", "Spiral Galaxy", SolidCategory.SKY, 1, false, 0xFFEDE8FA.toInt(),
            smooth(0.2f, ellipsoid(1.05f, 0.28f, 1.05f), sphere(0.55f)), listOf(Decor(DecorKind.BALL, 0f, 0f, 0f, 0.25f, GOLD, 0f))
        ),
        SolidDef("ring_nebula", "Ring Nebula", SolidCategory.SKY, 1, false, 0xFFE8F0FA.toInt(),
            smooth(0.2f, roundCyl(0.92f, 0.28f, 0.22f), sphere(0.52f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.15f, SKYBLUE, 1.45f))
        ),
        SolidDef("super_nova", "Supernova", SolidCategory.SKY, 2, false, 0xFFFFF6D0.toInt(),
            Sdf.bumps(sphere(0.82f), 0.26f, Sdf.rays(4))
        ),
        SolidDef("binary_stars", "Twin Stars", SolidCategory.SKY, 1, false, 0xFFFFF8D6.toInt(),
            smooth(0.35f, sphere(0.62f, -0.42f, 0f, 0f), sphere(0.62f, 0.42f, 0f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.1f, SKYBLUE, 1.4f))
        ),
        SolidDef("worm_hole", "Warp Throat", SolidCategory.SKY, 2, false, 0xFFEAF0F8.toInt(),
            Sdf.lathe(-0.85f, 0.85f, 0.08f) { y -> 0.42f + 0.52f * (y * y) }, listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.14f, LAVENDER, 1.52f))
        ),
        SolidDef("solar_flare", "Solar Flare", SolidCategory.SKY, 2, false, 0xFFFFF2D2.toInt(),
            smooth(0.2f, sphere(0.85f), spike(0.5f, 0.4f, 0f, 0.85f, 1.05f, 0f, 0.25f, 0.08f))
        ),
        SolidDef("dark_nebula", "Dust Cloud", SolidCategory.SKY, 1, false, 0xFFEDEAF2.toInt(),
            smooth(0.28f, sphere(0.65f, 0f, 0.1f, 0f), sphere(0.55f, 0.45f, -0.1f, 0f), sphere(0.55f, -0.45f, -0.1f, 0f))
        ),
        SolidDef("cosmic_string", "Filament", SolidCategory.SKY, 1, false, 0xFFE8F6FA.toInt(),
            smooth(0.25f, capsule(-0.65f, -0.2f, 0f, 0.65f, 0.2f, 0f, 0.42f), sphere(0.52f))
        ),
        SolidDef("kuiper_rock", "Kuiper Rock", SolidCategory.SKY, 1, false, 0xFFEFECE6.toInt(),
            smooth(0.3f, sphere(0.65f, -0.38f, 0f, 0f), sphere(0.58f, 0.45f, 0.1f, 0f))
        ),
        SolidDef("oort_comet", "Ice Comet", SolidCategory.SKY, 1, false, 0xFFE2F4FA.toInt(),
            smooth(0.3f, sphere(0.72f, 0f, 0f, 0.35f), spike(0f, 0f, 0.2f, 0f, 0f, -1.25f, 0.45f, 0.08f))
        ),
        SolidDef("solar_corona", "Sun Corona", SolidCategory.SKY, 1, false, 0xFFFFF8D6.toInt(),
            Sdf.bumps(sphere(0.86f), 0.15f, Sdf.lobes(12))
        ),
        SolidDef("thunder_cloud", "Thunder Nimbus", SolidCategory.SKY, 1, true, 0xFFE6EBF5.toInt(),
            smooth(0.28f, sphere(0.65f, 0f, 0.15f, 0f), sphere(0.52f, 0.5f, 0f, 0f), sphere(0.52f, -0.5f, 0f, 0f)), listOf(Decor(DecorKind.BALL, 0f, -0.85f, 0f, 0.15f, GOLD, 0.05f))
        ),
        SolidDef("lightning_bolt", "Lightning Bolt", SolidCategory.SKY, 2, true, 0xFFFFFAD6.toInt(),
            smooth(0.18f, capsule(0.25f, 0.75f, 0f, -0.1f, 0.1f, 0f, 0.22f), capsule(-0.1f, 0.1f, 0f, 0.15f, 0.1f, 0f, 0.22f), capsule(0.15f, 0.1f, 0f, -0.25f, -0.75f, 0f, 0.22f))
        ),
        SolidDef("tornado", "Twister", SolidCategory.SKY, 2, true, 0xFFEBEFF5.toInt(),
            Sdf.lathe(-0.85f, 0.85f, 0.08f) { y -> 0.32f + 0.52f * ((y + 0.85f) / 1.7f) }
        ),
        SolidDef("rainbow_arch", "Rainbow Arch", SolidCategory.SKY, 1, true, 0xFFFFF4EC.toInt(),
            smooth(0.18f, roundCyl(0.92f, 0.25f, 0.18f), sphere(0.42f)), listOf(Decor(DecorKind.RING, 0f, 0f, 1f, 0.08f, RED, 0.94f), Decor(DecorKind.RING, 0f, 0f, 1f, 0.08f, SKYBLUE, 0.76f))
        ),
        SolidDef("wind_gust", "Wind Spiral", SolidCategory.SKY, 1, false, 0xFFE8F6FA.toInt(),
            smooth(0.22f, ellipsoid(0.95f, 0.45f, 0.75f), capsule(-0.55f, 0f, 0f, 0.55f, 0f, 0f, 0.35f))
        ),
        SolidDef("hurricane", "Vortex Storm", SolidCategory.SKY, 1, false, 0xFFEAEFF6.toInt(),
            Sdf.bumps(ellipsoid(1.05f, 0.35f, 1.05f), 0.08f, Sdf.lobes(3)), listOf(Decor(DecorKind.BALL, 0f, 0f, 0f, 0.2f, SKYBLUE, 0f))
        ),
        SolidDef("fog_bank", "Stratus Layer", SolidCategory.SKY, 0, false, 0xFFF0F4FA.toInt(),
            ellipsoid(1.12f, 0.42f, 0.92f)
        ),
        SolidDef("hail_stone", "Hailstone", SolidCategory.SKY, 0, false, 0xFFEDF6FC.toInt(),
            smooth(0.15f, sphere(0.85f), octahedron(0.88f, 0.12f))
        ),
        SolidDef("aurora_wave", "Aurora Ribbon", SolidCategory.SKY, 1, true, 0xFFE2F8F0.toInt(),
            smooth(0.22f, roundBox(0.95f, 0.75f, 0.22f, 0.16f), Sdf.bumps(sphere(0.82f), 0.08f, Sdf.lobes(3)))
        ),
        SolidDef("sun_shower", "Sun Shower", SolidCategory.SKY, 1, true, 0xFFFFF8E2.toInt(),
            smooth(0.25f, sphere(0.65f, -0.3f, 0.1f, 0f), sphere(0.55f, 0.35f, 0f, 0f)), listOf(Decor(DecorKind.BALL, 0.45f, 0.45f, 0f, 0.22f, GOLD, 0.05f))
        ),
        SolidDef("moon_crescent", "Slim Crescent", SolidCategory.SKY, 1, true, 0xFFF6F6FF.toInt(),
            smooth(0.25f, sphere(0.5f), Sdf.carve(sphere(0.95f), 0.15f, sphere(0.75f, 0.85f, 0f, 0f)))
        ),
        SolidDef("moon_half", "Half Moon", SolidCategory.SKY, 0, true, 0xFFF2F2FA.toInt(),
            Sdf.floor(sphere(0.95f), -0.25f)
        ),
        SolidDef("moon_gibbous", "Gibbous Moon", SolidCategory.SKY, 0, false, 0xFFF2F4FC.toInt(),
            smooth(0.28f, sphere(0.88f), sphere(0.72f, 0.32f, 0f, 0f))
        ),
        SolidDef("storm_nimbus", "Anvil Cloud", SolidCategory.SKY, 1, true, 0xFFE4E8F2.toInt(),
            smooth(0.2f, roundBox(0.88f, 0.28f, 0.65f, 0.16f, 0f, 0.45f, 0f), sphere(0.65f, 0f, -0.15f, 0f))
        ),
        SolidDef("sunset_cloud", "Sunset Cloud", SolidCategory.SKY, 0, true, 0xFFFFE8E0.toInt(),
            smooth(0.32f, sphere(0.62f, 0f, 0.1f, 0f), sphere(0.5f, 0.55f, 0f, 0f), sphere(0.5f, -0.55f, 0f, 0f))
        ),
        SolidDef("crystal_shard", "Crystal Shard", SolidCategory.SKY, 1, true, 0xFFEDF6FC.toInt(),
            smooth(0.14f, octahedron(1.05f, 0.12f), roundCyl(0.48f, 0.85f, 0.1f))
        ),
        SolidDef("crystal_cluster", "Cluster Shard", SolidCategory.SKY, 2, true, 0xFFF0EAFC.toInt(),
            smooth(0.18f, spike(0f, -0.6f, 0f, 0f, 0.95f, 0f, 0.32f, 0.08f), spike(0.25f, -0.6f, 0f, 0.55f, 0.65f, 0.2f, 0.24f, 0.06f), spike(-0.25f, -0.6f, 0f, -0.55f, 0.65f, -0.2f, 0.24f, 0.06f))
        ),
        SolidDef("amethyst_geode", "Geode Stone", SolidCategory.SKY, 1, false, 0xFFF2EAF8.toInt(),
            Sdf.carve(sphere(0.95f), 0.18f, sphere(0.45f, 0.72f, 0.45f, 0.45f)), listOf(Decor(DecorKind.BALL, 0.55f, 0.35f, 0.35f, 0.16f, LAVENDER, 0f))
        ),
        SolidDef("bismuth_cube", "Hopper Cube", SolidCategory.SKY, 1, false, 0xFFEBF6F6.toInt(),
            smooth(0.12f, roundBox(0.78f, 0.78f, 0.78f, 0.15f), roundBox(0.55f, 0.55f, 0.55f, 0.15f))
        ),
        SolidDef("ice_stalactite", "Frost Dagger", SolidCategory.SKY, 1, true, 0xFFE6F5FC.toInt(),
            spike(0f, 0.85f, 0f, 0f, -1.05f, 0f, 0.55f, 0.08f)
        ),
        SolidDef("fire_ember", "Glowing Spark", SolidCategory.SKY, 1, false, 0xFFFFE8DC.toInt(),
            Sdf.bumps(sphere(0.85f), 0.16f, Sdf.lobes(5))
        ),
        SolidDef("smoke_poof", "Smoke Poof", SolidCategory.SKY, 1, false, 0xFFEDEAF2.toInt(),
            smooth(0.28f, sphere(0.6f), sphere(0.45f, 0.4f, 0.3f, 0f), sphere(0.45f, -0.4f, -0.3f, 0f))
        ),
        SolidDef("spark_four", "Glint Spark", SolidCategory.SKY, 1, false, 0xFFFFF8D6.toInt(),
            Sdf.puff(Sdf.star2(4, 0.35f, 1.15f, 2.5f), 0.32f, 0.22f)
        ),
        SolidDef("prism_rainbow", "Dispersion Prism", SolidCategory.SKY, 0, false, 0xFFEDF8FC.toInt(),
            Sdf.puff(Sdf.triangle2(1.05f, 0.18f), 0.55f, 0.18f), listOf(Decor(DecorKind.PIP, 0f, 0f, 1f, 0.16f, SKYBLUE))
        ),
        SolidDef("sun_burst", "Solar Corona", SolidCategory.SKY, 2, false, 0xFFFFF4C4.toInt(),
            Sdf.bumps(sphere(0.84f), 0.22f, Sdf.lobes(8))
        ),
        SolidDef("moon_harvest", "Harvest Moon", SolidCategory.SKY, 0, false, 0xFFFFF0B8.toInt(),
            sphere(1.0f), listOf(Decor(DecorKind.PIP, 0.3f, 0.4f, 0.8f, 0.15f, 0xFFE0C470.toInt()), Decor(DecorKind.PIP, -0.4f, -0.2f, 0.8f, 0.18f, 0xFFE0C470.toInt()))
        ),
        SolidDef("north_star", "Polaris Star", SolidCategory.SKY, 2, false, 0xFFF0F6FF.toInt(),
            Sdf.puff(Sdf.star2(8, 0.42f, 1.15f, 2f), 0.32f, 0.24f)
        ),
        SolidDef("sky_lantern", "Sky Lantern", SolidCategory.SKY, 1, true, 0xFFFFE8DC.toInt(),
            smooth(0.16f, roundBox(0.65f, 0.85f, 0.65f, 0.2f), roundCone(0.55f, 0.35f, 0.35f, y0 = -0.75f)), listOf(Decor(DecorKind.BALL, 0f, 0f, 1f, 0.12f, GOLD, 0.02f))
        ),
        SolidDef("drone_sky", "Quad Drone", SolidCategory.SKY, 2, true, 0xFFEBF0F6.toInt(),
            smooth(0.18f, roundBox(0.45f, 0.22f, 0.45f, 0.14f), capsule(-0.75f, 0f, -0.75f, 0.75f, 0f, 0.75f, 0.12f), capsule(-0.75f, 0f, 0.75f, 0.75f, 0f, -0.75f, 0.12f)), listOf(Decor(DecorKind.BALL, 0f, 0.18f, 0f, 0.12f, RED, 0.05f))
        ),
        SolidDef("weather_balloon", "Sonde Balloon", SolidCategory.SKY, 1, true, 0xFFFFFFFA.toInt(),
            smooth(0.2f, sphere(0.82f, 0f, 0.25f, 0f), roundBox(0.25f, 0.25f, 0.25f, 0.08f, 0f, -0.75f, 0f))
        ),
        SolidDef("wind_sock", "Wind Sock", SolidCategory.SKY, 1, false, 0xFFFFE4DC.toInt(),
            roundCone(0.55f, 0.22f, 1.15f, y0 = -0.55f), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, RED, 0.45f))
        ),
        SolidDef("meteor_streak", "Meteor Streak", SolidCategory.SKY, 2, false, 0xFFFFF2DC.toInt(),
            smooth(0.25f, sphere(0.65f, 0.35f, 0.35f, 0.35f), spike(0.35f, 0.35f, 0.35f, -0.65f, -0.65f, -0.65f, 0.45f, 0.08f))
        ),
        SolidDef("starlight_prism", "Starlight Gem", SolidCategory.SKY, 1, false, 0xFFEBF6FF.toInt(),
            smooth(0.14f, octahedron(1.08f, 0.14f), Sdf.puff(Sdf.star2(4, 0.5f, 1.0f), 0.35f, 0.15f))
        ),
        SolidDef("satellite_dish", "Radar Dish", SolidCategory.SKY, 1, true, 0xFFEDF0F5.toInt(),
            smooth(0.2f, sphere(0.52f), Sdf.floor(sphere(0.92f), -0.25f), roundCone(0.55f, 0.25f, 0.65f, y0 = -0.65f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0f, 0.06f, INK, 0.45f))
        ),
        SolidDef("space_station", "Orbital Hub", SolidCategory.SKY, 2, false, 0xFFEAF2F8.toInt(),
            smooth(0.18f, sphere(0.55f), roundCyl(0.28f, 1.25f, 0.08f), roundBox(1.15f, 0.08f, 0.35f, 0.06f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.12f, SKYBLUE, 1.15f))
        ),
        SolidDef("space_shuttle", "Space Orbiter", SolidCategory.SKY, 2, true, 0xFFF4F6FA.toInt(),
            smooth(0.18f, capsule(0f, 0f, -0.75f, 0f, 0f, 0.75f, 0.38f), Sdf.puff(Sdf.triangle2(1.15f, 0.14f), 0.15f, 0.08f)), listOf(Decor(DecorKind.PIP, 0f, 0.18f, 0.65f, 0.16f, INK))
        ),
        SolidDef("lunar_lander", "Moon Lander", SolidCategory.SKY, 2, true, 0xFFFFF4D6.toInt(),
            smooth(0.16f, roundBox(0.65f, 0.45f, 0.65f, 0.16f, 0f, 0.2f, 0f), roundCyl(0.75f, 0.25f, 0.1f, 0f, -0.35f, 0f)), listOf(Decor(DecorKind.BALL, 0.55f, -0.55f, 0.55f, 0.1f, GOLD, 0.02f), Decor(DecorKind.BALL, -0.55f, -0.55f, 0.55f, 0.1f, GOLD, 0.02f))
        ),
        SolidDef("mars_rover", "Mars Buggy", SolidCategory.SKY, 2, true, 0xFFFFEAD8.toInt(),
            smooth(0.16f, roundBox(0.68f, 0.35f, 0.85f, 0.18f), sphere(0.22f, 0.55f, -0.3f, 0.45f), sphere(0.22f, -0.55f, -0.3f, 0.45f), sphere(0.22f, 0.55f, -0.3f, -0.45f), sphere(0.22f, -0.55f, -0.3f, -0.45f)), listOf(Decor(DecorKind.CONE, 0f, 1f, 0.2f, 0.06f, INK, 0.38f))
        ),
        SolidDef("reentry_pod", "Reentry Cone", SolidCategory.SKY, 1, true, 0xFFFFF0E2.toInt(),
            smooth(0.16f, roundCone(0.85f, 0.38f, 0.95f, y0 = -0.55f), roundCyl(0.85f, 0.14f, 0.08f, 0f, -0.55f, 0f)), listOf(Decor(DecorKind.PIP, 0f, 0.1f, 1f, 0.16f, SKYBLUE))
        ),
        SolidDef("space_probe", "Deep Probe", SolidCategory.SKY, 2, false, 0xFFE8EEF6.toInt(),
            smooth(0.18f, sphere(0.55f), capsule(0f, -0.85f, 0f, 0f, 0.85f, 0f, 0.12f), roundCyl(0.75f, 0.08f, 0.06f)), listOf(Decor(DecorKind.BALL, 0f, 0.9f, 0f, 0.12f, GOLD, 0.02f))
        ),
        SolidDef("stargate", "Ring Portal", SolidCategory.SKY, 2, false, 0xFFE8E5F6.toInt(),
            smooth(0.16f, roundCyl(0.95f, 0.22f, 0.16f), sphere(0.48f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.12f, SKYBLUE, 1.25f))
        ),
        SolidDef("space_pod", "EVA Bubble", SolidCategory.SKY, 1, true, 0xFFF0F4FA.toInt(),
            smooth(0.2f, sphere(0.82f), roundBox(0.45f, 0.35f, 0.35f, 0.14f, 0f, -0.45f, 0f)), listOf(Decor(DecorKind.PIP, 0f, 0.15f, 1f, 0.42f, SKYBLUE))
        ),
        SolidDef("warp_gate", "Warp Ring", SolidCategory.SKY, 2, false, 0xFFEBF0FA.toInt(),
            smooth(0.16f, roundCyl(0.92f, 0.25f, 0.18f), roundBox(0.45f, 0.45f, 0.45f, 0.15f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.15f, PINK, 1.35f))
        ),
        SolidDef("dyson_node", "Power Node", SolidCategory.SKY, 1, false, 0xFFFFF8D6.toInt(),
            smooth(0.15f, octahedron(0.85f, 0.14f), roundBox(0.65f, 0.65f, 0.65f, 0.16f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.12f, GOLD, 1.25f))
        ),
        SolidDef("space_buoy", "Orbital Buoy", SolidCategory.SKY, 1, true, 0xFFFFEBE6.toInt(),
            smooth(0.2f, sphere(0.68f), capsule(0f, -0.65f, 0f, 0f, 0.75f, 0f, 0.16f)), listOf(Decor(DecorKind.BALL, 0f, 1f, 0f, 0.15f, RED, 0.05f))
        ),
        SolidDef("plasma_ball", "Plasma Orb", SolidCategory.SKY, 0, false, 0xFFF3E8FC.toInt(),
            sphere(0.92f), listOf(Decor(DecorKind.BALL, 0f, 0f, 0f, 0.28f, PINK, 0f), Decor(DecorKind.RING, 0.5f, 0.8f, 0.2f, 0.08f, SKYBLUE, 1.25f))
        ),
        SolidDef("ray_burst", "Diffraction", SolidCategory.SKY, 2, false, 0xFFFFF8D2.toInt(),
            Sdf.puff(Sdf.star2(6, 0.42f, 1.15f, 2f), 0.3f, 0.2f)
        ),
        SolidDef("star_cluster", "Star Swarm", SolidCategory.SKY, 1, false, 0xFFFFF6D8.toInt(),
            smooth(0.25f, sphere(0.65f), sphere(0.42f, 0.45f, 0.35f, 0f), sphere(0.42f, -0.45f, -0.35f, 0f)), listOf(Decor(DecorKind.BALL, 0.45f, 0.35f, 0f, 0.12f, WHITE, 0.02f), Decor(DecorKind.BALL, -0.45f, -0.35f, 0f, 0.12f, WHITE, 0.02f))
        ),
        SolidDef("constellation", "Peg Star", SolidCategory.SKY, 1, false, 0xFFEDF2F8.toInt(),
            smooth(0.2f, sphere(0.55f), capsule(-0.55f, 0f, 0f, 0.55f, 0f, 0f, 0.2f), capsule(0f, -0.55f, 0f, 0f, 0.55f, 0f, 0.2f)), listOf(Decor(DecorKind.BALL, 0.6f, 0f, 0f, 0.14f, GOLD, 0.02f), Decor(DecorKind.BALL, -0.6f, 0f, 0f, 0.14f, GOLD, 0.02f))
        ),
        SolidDef("space_debris", "Cosmic Truss", SolidCategory.SKY, 1, false, 0xFFEDEAF0.toInt(),
            smooth(0.18f, roundBox(0.72f, 0.72f, 0.35f, 0.18f), sphere(0.52f))
        ),
        SolidDef("booster_rocket", "Rocket Booster", SolidCategory.SKY, 1, true, 0xFFF2F4F8.toInt(),
            smooth(0.18f, capsule(0f, -0.65f, 0f, 0f, 0.55f, 0f, 0.45f), roundCone(0.45f, 0.12f, 0.45f, y0 = 0.55f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, RED, 0.48f))
        ),
        SolidDef("alien_saucer", "Alien Cruiser", SolidCategory.SKY, 2, true, 0xFFE6EEF8.toInt(),
            smooth(0.18f, roundCyl(1.05f, 0.18f, 0.15f), sphere(0.58f, 0f, 0.22f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.06f, SKYBLUE, 0.95f))
        ),
        SolidDef("ice_core_comet", "Frozen Core", SolidCategory.SKY, 1, false, 0xFFE2F4FA.toInt(),
            smooth(0.25f, Sdf.bumps(sphere(0.82f), 0.12f, Sdf.lobes(5)), spike(0f, 0f, 0.2f, 0f, 0f, -1.15f, 0.38f, 0.08f))
        ),
        SolidDef("sun_spot_orb", "Active Star", SolidCategory.SKY, 1, false, 0xFFFFF2C6.toInt(),
            Sdf.carve(sphere(0.95f), 0.16f, sphere(0.28f, 0.65f, 0.35f, 0.55f)), listOf(Decor(DecorKind.PIP, 0.65f, 0.35f, 0.55f, 0.15f, 0xFF4A3A2A.toInt()))
        ),
        SolidDef("cosmic_egg", "Cosmic Egg", SolidCategory.SKY, 0, true, 0xFFFFF6EE.toInt(),
            smooth(0.42f, sphere(0.78f, 0f, -0.2f, 0f), sphere(0.54f, 0f, 0.45f, 0f)), listOf(Decor(DecorKind.RING, 0f, 1f, 0f, 0.08f, GOLD, 1.25f))
        ),
        SolidDef("stellar_pillar", "Gas Pillar", SolidCategory.SKY, 1, true, 0xFFEDEAF5.toInt(),
            smooth(0.28f, sphere(0.55f, 0f, 0.55f, 0f), sphere(0.62f, 0f, 0f, 0f), sphere(0.68f, 0f, -0.55f, 0f))
        ),
        SolidDef("void_portal", "Void Rift", SolidCategory.SKY, 2, false, 0xFFE8E2F6.toInt(),
            smooth(0.18f, ellipsoid(0.42f, 1.05f, 0.85f), roundCyl(0.65f, 0.25f, 0.15f)), listOf(Decor(DecorKind.RING, 1f, 0f, 0f, 0.12f, LAVENDER, 1.25f))
        ),
    )
}
