package com.alawain.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawain.app.R
import com.alawain.app.domain.CategoryShare
import com.alawain.app.domain.Money
import com.alawain.app.domain.layOutBlocks
import com.alawain.app.ui.common.colorOf
import com.alawain.app.ui.common.label
import com.alawain.app.ui.common.textOn
import com.alawain.app.ui.theme.AppTheme

private val Gap = 6.dp

/** The app's answer to its own name: spending as blocks, the biggest first. */
@Composable
fun SpendingBlocks(shares: List<CategoryShare>, modifier: Modifier = Modifier) {
    val blocks = remember(shares) { layOutBlocks(shares.map { it.halalas }) }
    // Enlarged text gets taller blocks to live in.
    val height = 200.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.7f)

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val fullWidth = maxWidth + Gap
        val fullHeight = maxHeight + Gap
        shares.forEachIndexed { index, share ->
            val block = blocks[index]
            SpendingBlock(
                share = share,
                isBiggest = index == 0,
                modifier = Modifier
                    .offset(x = fullWidth * block.x, y = fullHeight * block.y)
                    .size(width = fullWidth * block.width - Gap, height = fullHeight * block.height - Gap),
            )
        }
    }
}

@Composable
private fun SpendingBlock(share: CategoryShare, isBiggest: Boolean, modifier: Modifier) {
    val colors = AppTheme.colors
    val background = share.category?.let(colors::colorOf) ?: colors.soft
    val textColor = share.category?.let(colors::textOn) ?: colors.ink
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (isBiggest) 20.dp else 14.dp))
            .background(background)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = if (isBiggest) 16.dp else 9.dp, vertical = if (isBiggest) 14.dp else 5.dp),
        verticalArrangement = if (isBiggest) Arrangement.SpaceBetween else Arrangement.Center,
    ) {
        BlockText(
            text = stringResource(share.category?.label ?: R.string.home_rest),
            largest = if (isBiggest) 17.sp else 13.sp,
            color = textColor,
        )
        Column {
            BlockText(Money.format(share.halalas), if (isBiggest) 32.sp else 18.sp, textColor, isAmount = true)
            if (isBiggest) {
                BlockText(stringResource(R.string.home_share, share.percent), 13.sp, textColor)
            }
        }
    }
}

/** Shrinks to fit its block instead of being cut. */
@Composable
private fun BlockText(text: String, largest: TextUnit, color: Color, isAmount: Boolean = false) {
    val style = if (isAmount) MaterialTheme.typography.displaySmall else MaterialTheme.typography.labelLarge
    Text(
        text = text,
        style = style.copy(lineHeight = TextUnit.Unspecified),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(minFontSize = (9 / LocalDensity.current.fontScale).sp, maxFontSize = largest, stepSize = 1.sp),
    )
}
