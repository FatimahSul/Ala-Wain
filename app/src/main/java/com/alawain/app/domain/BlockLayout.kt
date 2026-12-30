package com.alawain.app.domain

/** Where one block goes, as fractions of the whole picture. */
data class Block(val x: Float, val y: Float, val width: Float, val height: Float)

/**
 * Splits a picture into blocks sized by amount, biggest first.
 *
 * Every cut gives the bigger side its share of what is left. The share is kept between 25% and 75%,
 * so a tiny amount still has room for its name. The numbers on the blocks are always exact.
 */
fun layOutBlocks(amounts: List<Long>): List<Block> {
    val blocks = mutableListOf<Block>()
    var free = Block(0f, 0f, 1f, 1f)
    amounts.forEachIndexed { index, amount ->
        val left = amounts.drop(index)
        if (left.size == 1) {
            blocks += free
            return@forEachIndexed
        }
        val share = (amount.toFloat() / left.sum()).coerceIn(0.25f, 0.75f)
        // The first cut makes a column, the next ones make rows, and a fifth block shares the last row.
        free = if (index == 0 || index == 3) {
            blocks += free.copy(width = free.width * share)
            free.copy(x = free.x + free.width * share, width = free.width * (1 - share))
        } else {
            blocks += free.copy(height = free.height * share)
            free.copy(y = free.y + free.height * share, height = free.height * (1 - share))
        }
    }
    return blocks
}
