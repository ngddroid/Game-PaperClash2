package com.ngstudio.landrush.paperclash.io3d.tools

import com.ngstudio.landrush.paperclash.io3d.engine.surface.CubeGrid
import com.ngstudio.landrush.paperclash.io3d.engine.surface.Planet
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidVariant
import com.ngstudio.landrush.paperclash.io3d.game.Palette
import com.ngstudio.landrush.paperclash.io3d.game.Themes
import com.ngstudio.landrush.paperclash.io3d.gl.PlanetGeometry
import org.junit.Test
import java.io.File
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Feeds the Godot art studio (`tools/godot`): every object's real game mesh and ornaments as an
 * OBJ with vertex colours (with a few paint splats so thumbnails look played), plus the theme
 * colours as JSON. Runs only when asked:
 * `./gradlew :app:testDebugUnitTest --tests '*ExportArtTest*' -PexportArt=tools/godot/meshes`
 */
class ExportArtTest {
    @Test
    fun export() {
        val dir = System.getProperty("export.art") ?: ""
        if (dir.isBlank()) return
        val out = File(dir)
        out.mkdirs()
        val splats = listOf(
            floatArrayOf(-0.45f, 0.55f, 0.7f) to 0xFFFF6B57.toInt(),
            floatArrayOf(0.75f, 0.05f, 0.55f) to 0xFF4BA3FF.toInt(),
            floatArrayOf(0.1f, 0.85f, -0.5f) to 0xFF2EC4A0.toInt(),
        )
        for (def in SolidLibrary.all) {
            val planet = Planet(def, SolidLibrary.shape(def.id), CubeGrid.of(20), SolidVariant(), 1, 3, 1)
            val geo = PlanetGeometry(planet)
            val inv = 1f / planet.scale
            val sb = StringBuilder()
            sb.append("# ${def.id} (${def.name}) — Paper Clash 2 game mesh, object units\n")
            val m = geo.mesh
            val nv = m.size / 8
            val base = 0xFFFDFBF6.toInt()
            for (v in 0 until nv) {
                val o = v * 8
                var x = m[o] * inv
                var y = m[o + 1] * inv
                var z = m[o + 2] * inv
                val l = sqrt(x * x + y * y + z * z)
                // paint: soft caps around the splat directions, a little raised
                var col = base
                var lift = 0f
                for ((d, c) in splats) {
                    val dl = sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2])
                    val dot = (x * d[0] + y * d[1] + z * d[2]) / (l * dl)
                    if (dot > 0.84f) {
                        col = c
                        lift = 0.035f * (1f - exp(-(dot - 0.84f) * 40f))
                    }
                }
                x += m[o + 3] * lift; y += m[o + 4] * lift; z += m[o + 5] * lift
                sb.append("v %.5f %.5f %.5f %.4f %.4f %.4f\n".format(x, y, z, Palette.r(col), Palette.g(col), Palette.b(col)))
            }
            for (v in 0 until nv) {
                val o = v * 8
                sb.append("vn %.4f %.4f %.4f\n".format(m[o + 3], m[o + 4], m[o + 5]))
            }
            val idx = geo.meshIndex
            var k = 0
            while (k < idx.size) {
                val a = (idx[k].toInt() and 0xFFFF) + 1
                val b = (idx[k + 1].toInt() and 0xFFFF) + 1
                val c = (idx[k + 2].toInt() and 0xFFFF) + 1
                sb.append("f $a//$a $b//$b $c//$c\n")
                k += 3
            }
            // ornaments: separate vertices (triangle list)
            val d = geo.decor
            val nd = d.size / 9
            val off = nv
            for (v in 0 until nd) {
                val o = v * 9
                sb.append("v %.5f %.5f %.5f %.4f %.4f %.4f\n".format(d[o] * inv, d[o + 1] * inv, d[o + 2] * inv, d[o + 6], d[o + 7], d[o + 8]))
            }
            for (v in 0 until nd) {
                val o = v * 9
                sb.append("vn %.4f %.4f %.4f\n".format(d[o + 3], d[o + 4], d[o + 5]))
            }
            var t = 0
            while (t + 2 < nd) {
                val a = off + t + 1
                sb.append("f $a//$a ${a + 1}//${a + 1} ${a + 2}//${a + 2}\n")
                t += 3
            }
            File(out, "${def.id}.obj").writeText(sb.toString())
        }
        // theme colours for the theme cards
        val js = StringBuilder("[\n")
        Themes.all.forEachIndexed { i, t ->
            fun hex(c: Int) = "\"#%06X\"".format(c and 0xFFFFFF)
            js.append("  {\"id\": \"${t.id}\", \"material\": \"${t.material.name}\", \"skyTop\": ${hex(t.skyTop)}, \"skyBottom\": ${hex(t.skyBottom)}, " +
                "\"base\": ${hex(t.base)}, \"shadow\": ${hex(t.shadow)}, \"light\": ${hex(t.light)}, \"accent\": ${hex(t.accent)}, \"gloss\": ${t.gloss}}")
            js.append(if (i < Themes.all.size - 1) ",\n" else "\n")
        }
        js.append("]\n")
        File(out, "themes.json").writeText(js.toString())
        File(out, "objects.txt").writeText(SolidLibrary.all.joinToString("\n") { "${it.id} ${it.category.name}" } + "\n")
    }
}
