package com.bksd.paging

/**
 * One offset page. With [total], end-of-pagination is exact; without it, a
 * page shorter than requested ends pagination.
 */
public class OffsetPage<T>(
    public val items: List<T>,
    public val total: Int? = null,
)
