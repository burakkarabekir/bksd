package com.bksd.realtime

import kotlinx.io.bytestring.ByteString

/** One WebSocket message, as sent or received. */
public sealed interface RealtimeFrame {
    /** A text message. */
    public data class Text(
        public val text: String,
    ) : RealtimeFrame

    /** A binary message. */
    public data class Binary(
        public val bytes: ByteString,
    ) : RealtimeFrame
}
