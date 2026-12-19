package com.bksd.sample.composeapp

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.bksd.foundation.Outcome
import com.bksd.realtime.ConnectionState
import com.bksd.realtime.RealtimeConnection
import com.bksd.realtime.RealtimeFrame
import com.bksd.realtime.realtimeConnection
import com.bksd.state.screenState
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.io.bytestring.ByteString

internal const val REALTIME_DEFAULT_URL = "wss://echo.websocket.org"
private const val SHOWN_FRAMES = 20

@Stable
internal class RealtimeDemo(
    private val httpClient: HttpClient,
    private val scope: CoroutineScope,
) {
    private class Link(
        val url: String,
        val gate: MutableStateFlow<Boolean>,
        val connection: RealtimeConnection,
        val job: Job,
    )

    val url = TextFieldState(REALTIME_DEFAULT_URL)
    val draft = TextFieldState()
    private var notice by mutableStateOf<String?>(null)
    private var frames by mutableStateOf<PersistentList<String>>(persistentListOf())
    private var link by mutableStateOf(open(REALTIME_DEFAULT_URL))

    val state: State<RealtimeState> =
        screenState(initialValue = RealtimeState(), scope = scope) {
            val current = link
            val connectionState by current.connection.state.collectAsState()
            val gateOpen by current.gate.collectAsState()
            val connected = connectionState == ConnectionState.Connected
            RealtimeState(
                gateOpen = gateOpen,
                status = connectionState.label(),
                connected = connected,
                canRetry = connectionState is ConnectionState.Waiting || connectionState is ConnectionState.Failed,
                canSend = connected && draft.text.isNotEmpty(),
                notice = notice,
                frames = frames,
            )
        }

    init {
        scope.launch {
            snapshotFlow { url.text.toString() }.drop(1).collect { link.gate.value = false }
        }
    }

    fun onAction(action: RealtimeAction) {
        when (action) {
            is RealtimeAction.GateChange -> {
                changeGate(action.open)
            }

            RealtimeAction.SendText -> {
                send(RealtimeFrame.Text(draft.text.toString()))
                draft.clearText()
            }

            RealtimeAction.SendBytes -> {
                send(RealtimeFrame.Binary(ByteString(1, 2, 3)))
            }

            RealtimeAction.RetryNow -> {
                link.connection.retryNow()
            }
        }
    }

    private fun changeGate(open: Boolean) {
        val wanted = url.text.toString()
        if (open && link.url != wanted) {
            link.job.cancel()
            link = open(wanted)
        }
        link.gate.value = open
    }

    private fun open(url: String): Link {
        val job = Job(scope.coroutineContext[Job])
        val linkScope = scope + job
        val gate = MutableStateFlow(false)
        val connection = realtimeConnection(httpClient = httpClient, url = url, gate = gate, scope = linkScope)
        linkScope.launch { connection.incoming.collect { frame -> show("Received: ${frame.label()}") } }
        return Link(url, gate, connection, job)
    }

    private fun send(frame: RealtimeFrame) {
        val connection = link.connection
        scope.launch {
            when (val result = connection.send(frame)) {
                is Outcome.Success -> {
                    notice = null
                    show("Sent: ${frame.label()}")
                }

                is Outcome.Failure -> {
                    notice = "Not sent: ${result.error.label()}"
                }
            }
        }
    }

    private fun show(line: String) {
        frames = (listOf(line) + frames).take(SHOWN_FRAMES).toPersistentList()
    }
}
