package com.bksd.paging

internal fun OffsetPage<*>.isLast(
    offset: Int,
    limit: Int,
): Boolean =
    when (val total = total) {
        null -> items.size < limit
        else -> offset + items.size >= total
    }
