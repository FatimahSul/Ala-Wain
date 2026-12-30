package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockLayoutTest {

    @Test
    fun `blocks fill the picture without overlapping, for any amounts`() {
        val cases = listOf(
            listOf(10L),
            listOf(9L, 1L),
            listOf(5L, 5L, 5L),
            listOf(1_000_000L, 1L, 1L, 1L),
            listOf(1500L, 420L, 280L, 180L, 120L),
            listOf(1L, 1L, 1L, 1L, 1L),
        )
        for (amounts in cases) {
            val blocks = layOutBlocks(amounts)
            assertEquals(amounts.size, blocks.size)
            assertEquals("$amounts", 1f, blocks.map { it.width * it.height }.sum(), 0.001f)
            blocks.forEach {
                assertTrue(it.x >= 0 && it.y >= 0 && it.x + it.width <= 1.001f && it.y + it.height <= 1.001f)
            }
            for (a in blocks) for (b in blocks) if (a !== b) {
                val apart = a.x + a.width <= b.x + 0.001f || b.x + b.width <= a.x + 0.001f ||
                    a.y + a.height <= b.y + 0.001f || b.y + b.height <= a.y + 0.001f
                assertTrue("$amounts: $a overlaps $b", apart)
            }
        }
    }

    @Test
    fun `the biggest takes its true share when there is room`() {
        assertEquals(0.6f, layOutBlocks(listOf(1500, 420, 280, 180, 120)).first().width, 0.001f)
    }

    @Test
    fun `nothing to draw gives nothing`() = assertTrue(layOutBlocks(emptyList()).isEmpty())
}
