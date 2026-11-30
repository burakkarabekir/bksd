package com.bksd.state

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource

/** The persisted shared state: each key's name mapped to its JSON-encoded value. */
public class PersistedState internal constructor(
    internal val values: Map<String, String>,
) {
    internal fun with(
        name: String,
        json: String,
    ): PersistedState = PersistedState(values + (name to json))

    override fun equals(other: Any?): Boolean = other is PersistedState && values == other.values

    override fun hashCode(): Int = values.hashCode()

    public companion object {
        /** No persisted values. */
        public val Empty: PersistedState = PersistedState(emptyMap())
    }
}

/** A shared key's persisted name and value serializer. */
public interface PersistedKey<T> {
    public val name: String
    public val serializer: KSerializer<T>
}

/**
 * Reads and writes [PersistedState] as a JSON object of key name to JSON value — the same
 * format AppState's DataStore sync wrote, so existing files keep working. An empty file is
 * [PersistedState.Empty].
 */
public object PersistedStateSerializer : OkioSerializer<PersistedState> {
    override val defaultValue: PersistedState = PersistedState.Empty

    override suspend fun readFrom(source: BufferedSource): PersistedState {
        val text = source.readUtf8()
        if (text.isEmpty()) return PersistedState.Empty
        return try {
            PersistedState(Json.decodeFromString<Map<String, String>>(text))
        } catch (e: SerializationException) {
            throw CorruptionException("Persisted state is not a JSON object of strings", e)
        }
    }

    override suspend fun writeTo(
        t: PersistedState,
        sink: BufferedSink,
    ) {
        sink.writeUtf8(Json.encodeToString(t.values))
    }
}
