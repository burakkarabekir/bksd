package com.bksd.paging

/** One cursor page. A null [nextCursor] ends pagination. */
public class CursorPage<T>(
    public val items: List<T>,
    public val nextCursor: String?,
)
