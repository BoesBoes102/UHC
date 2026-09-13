package com.boes.uhc.modifier

import org.bukkit.block.Block
import java.util.ArrayDeque

object ChainBreaker {

    private val diagonalOffsets = (-1..1).flatMap { dx ->
        (-1..1).flatMap { dy ->
            (-1..1).mapNotNull { dz ->
                if (dx == 0 && dy == 0 && dz == 0) null else Triple(dx, dy, dz)
            }
        }
    }

    fun collect(start: Block, limit: Int, matches: (Block) -> Boolean): List<Block> {
        val found = LinkedHashSet<Block>()
        val queue = ArrayDeque<Block>()

        found += start
        queue += start

        while (queue.isNotEmpty() && found.size < limit) {
            val current = queue.removeFirst()
            for ((dx, dy, dz) in diagonalOffsets) {
                val neighbour = current.getRelative(dx, dy, dz)
                if (neighbour in found || !matches(neighbour)) continue
                found += neighbour
                queue += neighbour
                if (found.size >= limit) break
            }
        }

        return found.toList()
    }

    fun collect(starts: Iterable<Block>, limit: Int, matches: (Block) -> Boolean): List<Block> {
        val found = LinkedHashSet<Block>()
        val queue = ArrayDeque<Block>()

        for (start in starts) {
            if (found.size >= limit) break
            if (!matches(start) || !found.add(start)) continue
            queue += start
        }

        while (queue.isNotEmpty() && found.size < limit) {
            val current = queue.removeFirst()
            for ((dx, dy, dz) in diagonalOffsets) {
                val neighbour = current.getRelative(dx, dy, dz)
                if (neighbour in found || !matches(neighbour)) continue
                found += neighbour
                queue += neighbour
                if (found.size >= limit) break
            }
        }

        return found.toList()
    }
}
