package com.ngstudio.landrush.paperclash.io3d.engine.ai

import com.ngstudio.landrush.paperclash.io3d.engine.core.IntList
import com.ngstudio.landrush.paperclash.io3d.engine.world.Player
import com.ngstudio.landrush.paperclash.io3d.engine.world.World

/**
 * Breadth-first search over the surface cells, shared by all brains on one board (single-threaded).
 * The surface has no walls and crossing your own ribbon is safe, so every cell is passable.
 */
class PathFinder(private val world: World) {
    private val size = world.size
    private val nbr = world.grid.nbr
    private val parent = IntArray(size)
    private val seen = IntArray(size)
    private val queue = IntArray(size)
    private var gen = 0

    /** Cells from the first step to the target (inclusive), filled by [toOwnLand]. */
    val path = IntList(256)

    /** Shortest 4-connected path from [p]'s cell to its nearest own land cell; -1 if it has none. */
    fun toOwnLand(p: Player): Int {
        gen++
        var head = 0
        var tail = 0
        val start = p.cell
        queue[tail++] = start
        seen[start] = gen
        parent[start] = -1
        var found = -1
        val own = world.owner
        while (head < tail) {
            val i = queue[head++]
            if (i != start && own[i] == p.id) {
                found = i
                break
            }
            val o = i * 4
            for (k in 0..3) {
                val j = nbr[o + k]
                if (seen[j] != gen) {
                    seen[j] = gen
                    parent[j] = i
                    queue[tail++] = j
                }
            }
        }
        path.clear()
        if (found < 0) return -1
        var c = found
        while (c != start && c >= 0) {
            path.add(c)
            c = parent[c]
        }
        var a = 0
        var b = path.size - 1
        while (a < b) {
            val t = path[a]
            path[a] = path[b]
            path[b] = t
            a++
            b--
        }
        return path.size
    }
}
