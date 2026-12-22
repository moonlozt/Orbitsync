package com.orbitsync.music.data

import com.orbitsync.music.domain.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.math.abs

enum class ListenTogetherConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    ERROR,
}

data class RoomUser(
    val userId: String,
    val username: String,
    val isHost: Boolean,
    val isConnected: Boolean = true,
)

data class RoomJoinRequest(
    val userId: String,
    val username: String,
)

data class RoomSuggestion(
    val suggestionId: String,
    val fromUsername: String,
    val track: Track,
)

data class ListenTogetherState(
    val connectionState: ListenTogetherConnectionState = ListenTogetherConnectionState.DISCONNECTED,
    val serverUrl: String = DEFAULT_METROSERVER_URL,
    val roomCode: String? = null,
    val userId: String? = null,
    val username: String = "",
    val isHost: Boolean = false,
    val waitingForApproval: Boolean = false,
    val users: List<RoomUser> = emptyList(),
    val pendingJoinRequests: List<RoomJoinRequest> = emptyList(),
    val pendingSuggestions: List<RoomSuggestion> = emptyList(),
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) {
    val inRoom: Boolean get() = !roomCode.isNullOrBlank()
}

sealed class ListenTogetherRemoteEvent {
    data class SyncTrack(
        val track: Track,
        val positionMs: Long,
        val isPlaying: Boolean,
        val queue: List<Track> = emptyList(),
    ) : ListenTogetherRemoteEvent()

    data class Play(val positionMs: Long) : ListenTogetherRemoteEvent()
    data class Pause(val positionMs: Long) : ListenTogetherRemoteEvent()
    data class Seek(val positionMs: Long) : ListenTogetherRemoteEvent()
}

const val DEFAULT_METROSERVER_URL = "wss://metroserverx.meowery.eu/ws"

/**
 * Real-time Listen Together WebSocket sync client
 * (binary Protobuf3 + optional GZIP framing).
 */
object ListenTogetherClient {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val _state = MutableStateFlow(ListenTogetherState())
    val state: StateFlow<ListenTogetherState> = _state.asStateFlow()

    private val _remoteEvents = MutableSharedFlow<ListenTogetherRemoteEvent>(extraBufferCapacity = 32)
    val remoteEvents: SharedFlow<ListenTogetherRemoteEvent> = _remoteEvents.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var pingJob: Job? = null
    private var reconnectJob: Job? = null
    private var sessionToken: String? = null
    private var autoApproveJoins: Boolean = false
    private var manualDisconnect: Boolean = false
    private var reconnectAttempts: Int = 0
    private var pendingActionOnConnect: (() -> Unit)? = null
    private val requestSeq = AtomicLong(1L)
    private val hostSeq = AtomicLong(1L)
    private val pingSeq = AtomicLong(1L)
    @Volatile
    private var serverClockOffsetMs: Long = 0L

    fun setAutoApprove(enabled: Boolean) {
        autoApproveJoins = enabled
    }

    fun createRoom(serverUrl: String, username: String) {
        val cleanUser = username.trim().ifBlank { "Orbitsync Listener" }.take(40)
        val cleanUrl = serverUrl.trim().ifBlank { DEFAULT_METROSERVER_URL }
        connectAndRun(cleanUrl, cleanUser) {
            val payload = ProtoWriter().apply { writeString(1, cleanUser) }.toByteArray()
            sendEnvelope("create_room", payload)
            _state.update { it.copy(statusMessage = "Creating room...", errorMessage = null) }
        }
    }

    fun joinRoom(serverUrl: String, roomCode: String, username: String) {
        val cleanCode = roomCode.trim().uppercase().take(10)
        if (cleanCode.isBlank()) {
            _state.update { it.copy(errorMessage = "Enter a room code") }
            return
        }
        val cleanUser = username.trim().ifBlank { "Orbitsync Listener" }.take(40)
        val cleanUrl = serverUrl.trim().ifBlank { DEFAULT_METROSERVER_URL }
        connectAndRun(cleanUrl, cleanUser) {
            val payload = ProtoWriter().apply {
                writeString(1, cleanCode)
                writeString(2, cleanUser)
            }.toByteArray()
            sendEnvelope("join_room", payload)
            _state.update {
                it.copy(
                    waitingForApproval = true,
                    statusMessage = "Waiting for host approval...",
                    errorMessage = null,
                )
            }
        }
    }

    fun approveJoin(userId: String) {
        val payload = ProtoWriter().apply { writeString(1, userId) }.toByteArray()
        sendEnvelope("approve_join", payload)
        _state.update { st ->
            st.copy(pendingJoinRequests = st.pendingJoinRequests.filterNot { it.userId == userId })
        }
    }

    fun rejectJoin(userId: String, reason: String = "Declined by host") {
        val payload = ProtoWriter().apply {
            writeString(1, userId)
            writeString(2, reason)
        }.toByteArray()
        sendEnvelope("reject_join", payload)
        _state.update { st ->
            st.copy(pendingJoinRequests = st.pendingJoinRequests.filterNot { it.userId == userId })
        }
    }

    fun kickUser(userId: String) {
        val payload = ProtoWriter().apply {
            writeString(1, userId)
            writeString(2, "Removed by host")
        }.toByteArray()
        sendEnvelope("kick_user", payload)
    }

    fun transferHost(newHostId: String) {
        val payload = ProtoWriter().apply { writeString(1, newHostId) }.toByteArray()
        sendEnvelope("transfer_host", payload)
    }

    fun requestSync() {
        if (!_state.value.inRoom) return
        sendEnvelope("request_sync", ByteArray(0))
    }

    fun sendBufferReady(trackId: String) {
        if (!_state.value.inRoom || trackId.isBlank()) return
        val payload = ProtoWriter().apply { writeString(1, trackId) }.toByteArray()
        sendEnvelope("buffer_ready", payload)
    }

    fun broadcastTrackChange(track: Track, positionMs: Long = 0L, queue: List<Track> = emptyList()) {
        val st = _state.value
        if (!st.inRoom || !st.isHost) return
        val payload = ProtoWriter().apply {
            writeString(1, "change_track")
            writeString(2, track.id)
            writeInt64(3, positionMs.coerceAtLeast(0L))
            writeBytes(4, encodeTrackInfo(track))
            queue.take(50).forEach { q -> writeBytes(6, encodeTrackInfo(q)) }
            writeBool(12, queue.isNotEmpty())
            writeUInt64(14, hostSeq.getAndIncrement())
        }.toByteArray()
        sendEnvelope("playback_action", payload)
        _state.update { it.copy(currentTrack = track, positionMs = positionMs) }
    }

    fun broadcastPlay(positionMs: Long) {
        val st = _state.value
        if (!st.inRoom || !st.isHost) return
        val payload = ProtoWriter().apply {
            writeString(1, "play")
            writeInt64(3, positionMs.coerceAtLeast(0L))
            writeInt64(11, System.currentTimeMillis() + serverClockOffsetMs)
            writeUInt64(14, hostSeq.getAndIncrement())
        }.toByteArray()
        sendEnvelope("playback_action", payload)
        _state.update { it.copy(isPlaying = true, positionMs = positionMs) }
    }

    fun broadcastPause(positionMs: Long) {
        val st = _state.value
        if (!st.inRoom || !st.isHost) return
        val payload = ProtoWriter().apply {
            writeString(1, "pause")
            writeInt64(3, positionMs.coerceAtLeast(0L))
            writeInt64(11, System.currentTimeMillis() + serverClockOffsetMs)
            writeUInt64(14, hostSeq.getAndIncrement())
        }.toByteArray()
        sendEnvelope("playback_action", payload)
        _state.update { it.copy(isPlaying = false, positionMs = positionMs) }
    }

    fun broadcastSeek(positionMs: Long) {
        val st = _state.value
        if (!st.inRoom || !st.isHost) return
        val payload = ProtoWriter().apply {
            writeString(1, "seek")
            writeInt64(3, positionMs.coerceAtLeast(0L))
            writeInt64(11, System.currentTimeMillis() + serverClockOffsetMs)
            writeUInt64(14, hostSeq.getAndIncrement())
        }.toByteArray()
        sendEnvelope("playback_action", payload)
        _state.update { it.copy(positionMs = positionMs) }
    }

    fun suggestTrack(track: Track) {
        val st = _state.value
        if (!st.inRoom || st.isHost) return
        val payload = ProtoWriter().apply { writeBytes(1, encodeTrackInfo(track)) }.toByteArray()
        sendEnvelope("suggest_track", payload)
    }

    fun approveSuggestion(suggestionId: String) {
        val payload = ProtoWriter().apply { writeString(1, suggestionId) }.toByteArray()
        sendEnvelope("approve_suggestion", payload)
        _state.update { st ->
            st.copy(pendingSuggestions = st.pendingSuggestions.filterNot { it.suggestionId == suggestionId })
        }
    }

    fun rejectSuggestion(suggestionId: String) {
        val payload = ProtoWriter().apply {
            writeString(1, suggestionId)
            writeString(2, "Declined")
        }.toByteArray()
        sendEnvelope("reject_suggestion", payload)
        _state.update { st ->
            st.copy(pendingSuggestions = st.pendingSuggestions.filterNot { it.suggestionId == suggestionId })
        }
    }

    fun leaveRoom() {
        manualDisconnect = true
        runCatching { sendEnvelope("leave_room", ByteArray(0)) }
        disconnectInternal(clearRoom = true)
    }

    private fun connectAndRun(serverUrl: String, username: String, isReconnect: Boolean = false, action: () -> Unit) {
        disconnectInternal(clearRoom = false)
        manualDisconnect = false
        pendingActionOnConnect = action
        _state.update {
            it.copy(
                connectionState = when {
                    isReconnect && reconnectAttempts <= 1 -> it.connectionState
                    isReconnect -> ListenTogetherConnectionState.RECONNECTING
                    else -> ListenTogetherConnectionState.CONNECTING
                },
                serverUrl = serverUrl,
                username = username,
                waitingForApproval = if (isReconnect) it.waitingForApproval else false,
                errorMessage = null,
                statusMessage = when {
                    isReconnect && reconnectAttempts <= 1 -> null
                    isReconnect -> "Reconnecting..."
                    else -> "Connecting..."
                },
            )
        }
        val request = Request.Builder()
            .url(serverUrl)
            .header("User-Agent", "Orbitsync/1.0.0 (Android)")
            .build()

        webSocket = okHttp.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectAttempts = 0
                _state.update {
                    it.copy(
                        connectionState = ListenTogetherConnectionState.CONNECTED,
                        statusMessage = null,
                        errorMessage = null,
                    )
                }
                sendClientCapabilities()
                startPingLoop()
                val next = pendingActionOnConnect
                pendingActionOnConnect = null
                next?.invoke()
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                handleIncomingEnvelope(bytes.toByteArray())
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                pingJob?.cancel()
                if (this@ListenTogetherClient.webSocket === webSocket) {
                    this@ListenTogetherClient.webSocket = null
                    val blockedByServer = code == 1008 || reason.contains("blocked", ignoreCase = true)
                    if (!manualDisconnect && !blockedByServer && !sessionToken.isNullOrBlank()) {
                        scheduleReconnect()
                    } else {
                        if (blockedByServer) sessionToken = null
                        _state.update {
                            it.copy(
                                connectionState = if (blockedByServer) ListenTogetherConnectionState.ERROR else ListenTogetherConnectionState.DISCONNECTED,
                                roomCode = null,
                                isHost = false,
                                waitingForApproval = false,
                                users = emptyList(),
                                pendingJoinRequests = emptyList(),
                                pendingSuggestions = emptyList(),
                                errorMessage = if (blockedByServer) reason.ifBlank { "Connection rejected by server." } else null,
                                statusMessage = null,
                            )
                        }
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                pingJob?.cancel()
                if (this@ListenTogetherClient.webSocket === webSocket) {
                    this@ListenTogetherClient.webSocket = null
                    if (!manualDisconnect && !sessionToken.isNullOrBlank() && reconnectAttempts < 6) {
                        scheduleReconnect()
                    } else {
                        val friendlyMsg = when {
                            t.message?.contains("abort", ignoreCase = true) == true ||
                                t.message?.contains("reset", ignoreCase = true) == true ->
                                "Connection interrupted. Please try again."
                            t.message?.contains("Unable to resolve host", ignoreCase = true) == true ->
                                "No internet connection. Check your network and try again."
                            else -> t.message ?: "Unable to connect to server."
                        }
                        _state.update {
                            it.copy(
                                connectionState = ListenTogetherConnectionState.ERROR,
                                waitingForApproval = false,
                                errorMessage = friendlyMsg,
                                statusMessage = null,
                            )
                        }
                    }
                }
            }
        })
    }

    private fun scheduleReconnect(delayOverrideMs: Long? = null) {
        val token = sessionToken ?: return
        val st = _state.value
        reconnectJob?.cancel()
        reconnectAttempts++
        val silentFirstRetry = reconnectAttempts == 1 && delayOverrideMs == null
        val backoffMs = delayOverrideMs ?: if (silentFirstRetry) 300L else (1_500L * reconnectAttempts).coerceAtMost(8_000L)
        if (!silentFirstRetry) {
            _state.update {
                it.copy(
                    connectionState = ListenTogetherConnectionState.RECONNECTING,
                    statusMessage = "Reconnecting...",
                    errorMessage = null,
                )
            }
        }
        reconnectJob = scope.launch {
            delay(backoffMs)
            if (manualDisconnect || sessionToken.isNullOrBlank()) return@launch
            connectAndRun(st.serverUrl, st.username, isReconnect = true) {
                val payload = ProtoWriter().apply { writeString(1, token) }.toByteArray()
                sendEnvelope("reconnect", payload)
            }
        }
    }

    private fun disconnectInternal(clearRoom: Boolean) {
        reconnectJob?.cancel()
        reconnectJob = null
        pingJob?.cancel()
        pingJob = null
        pendingActionOnConnect = null
        val ws = webSocket
        webSocket = null
        runCatching { ws?.close(1000, "Leaving room") }
        if (clearRoom) {
            sessionToken = null
            reconnectAttempts = 0
            _state.update {
                ListenTogetherState(
                    serverUrl = it.serverUrl,
                    username = it.username,
                )
            }
        }
    }

    private fun sendClientCapabilities() {
        val payload = ProtoWriter().apply {
            writeBool(1, true)
            writeBool(2, true)
            writeString(3, "1.0.0")
            writeString(4, "request_id")
            writeString(4, "origin_tag")
            writeString(4, "replace_queue")
            writeString(4, "host_sequence")
        }.toByteArray()
        sendEnvelope("client_capabilities", payload)
    }

    private fun startPingLoop() {
        pingJob?.cancel()
        pingJob = scope.launch {
            while (isActive) {
                delay(25_000L)
                val payload = ProtoWriter().apply {
                    writeInt64(1, System.currentTimeMillis())
                    writeUInt64(2, pingSeq.getAndIncrement())
                }.toByteArray()
                sendEnvelope("ping", payload)
            }
        }
    }

    private fun sendEnvelope(type: String, rawPayload: ByteArray) {
        val ws = webSocket ?: return
        val shouldCompress = rawPayload.size > 128
        val body = if (shouldCompress) gzipCompress(rawPayload) else rawPayload
        val envelopeBytes = ProtoWriter().apply {
            writeString(1, type)
            if (body.isNotEmpty()) writeBytes(2, body)
            if (shouldCompress) writeBool(3, true)
            writeUInt64(4, requestSeq.getAndIncrement())
        }.toByteArray()
        ws.send(envelopeBytes.toByteString())
    }

    private fun handleIncomingEnvelope(data: ByteArray) {
        runCatching {
            val env = decodeEnvelope(data)
            val payload = if (env.compressed && env.payload.isNotEmpty()) {
                gzipDecompress(env.payload)
            } else {
                env.payload
            }
            when (env.type) {
                "server_capabilities" -> {
                    // Handshake acknowledged
                }
                "room_created" -> {
                    val created = decodeRoomCreated(payload)
                    sessionToken = created.sessionToken
                    val me = RoomUser(created.userId, _state.value.username, isHost = true, isConnected = true)
                    _state.update {
                        it.copy(
                            roomCode = created.roomCode,
                            userId = created.userId,
                            isHost = true,
                            waitingForApproval = false,
                            users = listOf(me),
                            statusMessage = "Room ${created.roomCode} active",
                            errorMessage = null,
                        )
                    }
                }
                "join_request" -> {
                    val req = decodeJoinRequest(payload)
                    if (autoApproveJoins) {
                        approveJoin(req.userId)
                    } else {
                        _state.update { st ->
                            val updated = st.pendingJoinRequests.filterNot { it.userId == req.userId } + req
                            st.copy(pendingJoinRequests = updated)
                        }
                    }
                }
                "join_approved" -> {
                    val approved = decodeJoinApproved(payload)
                    sessionToken = approved.sessionToken
                    val roomState = approved.state
                    _state.update {
                        it.copy(
                            roomCode = approved.roomCode,
                            userId = approved.userId,
                            isHost = roomState?.hostId == approved.userId,
                            waitingForApproval = false,
                            users = roomState?.users.orEmpty(),
                            currentTrack = roomState?.currentTrack,
                            isPlaying = roomState?.isPlaying ?: false,
                            positionMs = roomState?.positionMs ?: 0L,
                            statusMessage = "Joined room ${approved.roomCode}",
                            errorMessage = null,
                        )
                    }
                    roomState?.currentTrack?.let { track ->
                        val adjustedPos = computeAdjustedPosition(roomState.positionMs, roomState.lastUpdate, roomState.isPlaying)
                        _remoteEvents.tryEmit(
                            ListenTogetherRemoteEvent.SyncTrack(
                                track = track,
                                positionMs = adjustedPos,
                                isPlaying = roomState.isPlaying,
                                queue = roomState.queue,
                            ),
                        )
                    }
                }
                "join_rejected" -> {
                    val reason = decodeSingleString(payload, 1).ifBlank { "Join request declined" }
                    _state.update {
                        it.copy(
                            waitingForApproval = false,
                            errorMessage = reason,
                            statusMessage = null,
                        )
                    }
                }
                "user_joined" -> {
                    val (uid, uname) = decodeUserPair(payload)
                    _state.update { st ->
                        val exists = st.users.any { it.userId == uid }
                        val list = if (exists) {
                            st.users.map { if (it.userId == uid) it.copy(username = uname, isConnected = true) else it }
                        } else {
                            st.users + RoomUser(uid, uname, isHost = false, isConnected = true)
                        }
                        st.copy(users = list, statusMessage = "$uname joined")
                    }
                }
                "user_left" -> {
                    val (uid, uname) = decodeUserPair(payload)
                    _state.update { st ->
                        st.copy(
                            users = st.users.filterNot { it.userId == uid },
                            statusMessage = "$uname left",
                        )
                    }
                }
                "user_disconnected" -> {
                    val (uid, _) = decodeUserPair(payload)
                    _state.update { st ->
                        st.copy(users = st.users.map { if (it.userId == uid) it.copy(isConnected = false) else it })
                    }
                }
                "user_reconnected" -> {
                    val (uid, _) = decodeUserPair(payload)
                    _state.update { st ->
                        st.copy(users = st.users.map { if (it.userId == uid) it.copy(isConnected = true) else it })
                    }
                }
                "host_changed" -> {
                    val (newHostId, newHostName) = decodeUserPair(payload)
                    _state.update { st ->
                        st.copy(
                            isHost = st.userId == newHostId,
                            users = st.users.map { it.copy(isHost = it.userId == newHostId) },
                            statusMessage = "$newHostName is now host",
                        )
                    }
                }
                "kicked" -> {
                    val reason = decodeSingleString(payload, 1).ifBlank { "You were removed from the room" }
                    disconnectInternal(clearRoom = true)
                    _state.update { it.copy(errorMessage = reason) }
                }
                "sync_playback" -> {
                    val action = decodePlaybackAction(payload)
                    val st = _state.value
                    if (action.originUserId.isNotBlank() && action.originUserId == st.userId) return
                    val adjustedPos = computeAdjustedPosition(action.positionMs, action.serverTime, action.action == "play")
                    when (action.action) {
                        "change_track" -> {
                            val track = action.trackInfo ?: return
                            _state.update { it.copy(currentTrack = track, positionMs = adjustedPos) }
                            _remoteEvents.tryEmit(
                                ListenTogetherRemoteEvent.SyncTrack(
                                    track = track,
                                    positionMs = adjustedPos,
                                    isPlaying = true,
                                    queue = action.queue,
                                ),
                            )
                            sendBufferReady(track.id)
                        }
                        "play" -> {
                            _state.update { it.copy(isPlaying = true, positionMs = adjustedPos) }
                            _remoteEvents.tryEmit(ListenTogetherRemoteEvent.Play(adjustedPos))
                        }
                        "pause" -> {
                            _state.update { it.copy(isPlaying = false, positionMs = action.positionMs) }
                            _remoteEvents.tryEmit(ListenTogetherRemoteEvent.Pause(action.positionMs))
                        }
                        "seek" -> {
                            _state.update { it.copy(positionMs = adjustedPos) }
                            _remoteEvents.tryEmit(ListenTogetherRemoteEvent.Seek(adjustedPos))
                        }
                    }
                }
                "sync_state" -> {
                    val sync = decodeSyncState(payload)
                    val adjustedPos = computeAdjustedPosition(sync.positionMs, sync.lastUpdate, sync.isPlaying)
                    _state.update {
                        it.copy(
                            currentTrack = sync.currentTrack ?: it.currentTrack,
                            isPlaying = sync.isPlaying,
                            positionMs = adjustedPos,
                        )
                    }
                    sync.currentTrack?.let { track ->
                        _remoteEvents.tryEmit(
                            ListenTogetherRemoteEvent.SyncTrack(
                                track = track,
                                positionMs = adjustedPos,
                                isPlaying = sync.isPlaying,
                                queue = sync.queue,
                            ),
                        )
                    }
                }
                "suggestion_received" -> {
                    val sug = decodeSuggestionReceived(payload) ?: return
                    _state.update { st ->
                        st.copy(pendingSuggestions = st.pendingSuggestions + sug)
                    }
                }
                "pong" -> {
                    val (clientTime, serverRecv, serverSend) = decodePong(payload)
                    if (clientTime > 0L && serverRecv > 0L) {
                        val now = System.currentTimeMillis()
                        val rtt = (now - clientTime).coerceAtLeast(0L)
                        val serverMid = if (serverSend > 0L) (serverRecv + serverSend) / 2L else serverRecv
                        serverClockOffsetMs = serverMid - (clientTime + rtt / 2L)
                    }
                }
                "reconnected" -> {
                    val rec = decodeReconnected(payload)
                    val roomState = rec.state
                    _state.update {
                        it.copy(
                            connectionState = ListenTogetherConnectionState.CONNECTED,
                            roomCode = rec.roomCode.ifBlank { it.roomCode },
                            userId = rec.userId.ifBlank { it.userId },
                            isHost = rec.isHost,
                            waitingForApproval = false,
                            users = roomState?.users ?: it.users,
                            currentTrack = roomState?.currentTrack ?: it.currentTrack,
                            isPlaying = roomState?.isPlaying ?: it.isPlaying,
                            positionMs = roomState?.positionMs ?: it.positionMs,
                            statusMessage = null,
                            errorMessage = null,
                        )
                    }
                }
                "server_restarting" -> {
                    scheduleReconnect(delayOverrideMs = 5_000L)
                }
                "error" -> {
                    val (code, msg) = decodeUserPair(payload)
                    if (code.equals("invalid_session", ignoreCase = true) || code.equals("room_not_found", ignoreCase = true)) {
                        sessionToken = null
                    }
                    _state.update {
                        it.copy(
                            waitingForApproval = false,
                            errorMessage = msg.ifBlank { "Server error" },
                        )
                    }
                }
            }
        }
    }

    private fun computeAdjustedPosition(positionMs: Long, serverTimestampMs: Long, isPlaying: Boolean): Long {
        if (!isPlaying || serverTimestampMs <= 0L) return positionMs.coerceAtLeast(0L)
        val estimatedServerNow = System.currentTimeMillis() + serverClockOffsetMs
        val delta = (estimatedServerNow - serverTimestampMs).coerceIn(0L, 15_000L)
        return (positionMs + delta).coerceAtLeast(0L)
    }

    // ── Compact Proto3 Wire Codec for Listen Together sync frames ──

    private class ProtoWriter {
        private val out = ByteArrayOutputStream()

        fun writeVarint(v: Long) {
            var value = v
            while ((value and -128L) != 0L) {
                out.write(((value and 127L) or 128L).toInt())
                value = value ushr 7
            }
            out.write((value and 127L).toInt())
        }

        private fun writeTag(fieldNumber: Int, wireType: Int) {
            writeVarint(((fieldNumber shl 3) or wireType).toLong())
        }

        fun writeString(field: Int, value: String) {
            if (value.isEmpty()) return
            val bytes = value.toByteArray(Charsets.UTF_8)
            writeTag(field, 2)
            writeVarint(bytes.size.toLong())
            out.write(bytes)
        }

        fun writeBytes(field: Int, value: ByteArray) {
            if (value.isEmpty()) return
            writeTag(field, 2)
            writeVarint(value.size.toLong())
            out.write(value)
        }

        fun writeBool(field: Int, value: Boolean) {
            if (!value) return
            writeTag(field, 0)
            writeVarint(1L)
        }

        fun writeInt64(field: Int, value: Long) {
            if (value == 0L) return
            writeTag(field, 0)
            writeVarint(value)
        }

        fun writeUInt64(field: Int, value: Long) {
            if (value == 0L) return
            writeTag(field, 0)
            writeVarint(value)
        }

        fun toByteArray(): ByteArray = out.toByteArray()
    }

    private class ProtoReader(private val data: ByteArray) {
        var pos = 0

        fun hasMore(): Boolean = pos < data.size

        fun readVarint(): Long {
            var result = 0L
            var shift = 0
            while (pos < data.size && shift < 64) {
                val b = data[pos++].toInt() and 0xFF
                result = result or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return result
                shift += 7
            }
            return result
        }

        fun readBytes(): ByteArray {
            val len = readVarint().toInt().coerceIn(0, data.size - pos)
            val slice = data.copyOfRange(pos, pos + len)
            pos += len
            return slice
        }

        fun readString(): String = String(readBytes(), Charsets.UTF_8)

        fun readFixed32Float(): Float {
            if (pos + 4 > data.size) {
                pos = data.size
                return 1f
            }
            val f = ByteBuffer.wrap(data, pos, 4).order(ByteOrder.LITTLE_ENDIAN).float
            pos += 4
            return f
        }

        fun skipField(wireType: Int) {
            when (wireType) {
                0 -> readVarint()
                1 -> pos = (pos + 8).coerceAtMost(data.size)
                2 -> {
                    val len = readVarint().toInt().coerceAtLeast(0)
                    pos = (pos + len).coerceAtMost(data.size)
                }
                5 -> pos = (pos + 4).coerceAtMost(data.size)
                else -> pos = data.size
            }
        }
    }

    private data class DecodedEnvelope(val type: String, val payload: ByteArray, val compressed: Boolean, val requestId: Long)
    private data class DecodedRoomCreated(val roomCode: String, val userId: String, val sessionToken: String)
    private data class DecodedRoomState(
        val roomCode: String,
        val hostId: String,
        val users: List<RoomUser>,
        val currentTrack: Track?,
        val isPlaying: Boolean,
        val positionMs: Long,
        val lastUpdate: Long,
        val queue: List<Track>,
    )
    private data class DecodedJoinApproved(val roomCode: String, val userId: String, val sessionToken: String, val state: DecodedRoomState?)
    private data class DecodedReconnected(val roomCode: String, val userId: String, val state: DecodedRoomState?, val isHost: Boolean)
    private data class DecodedPlaybackAction(
        val action: String,
        val trackId: String,
        val positionMs: Long,
        val trackInfo: Track?,
        val queue: List<Track>,
        val serverTime: Long,
        val originUserId: String,
    )
    private data class DecodedSyncState(
        val currentTrack: Track?,
        val isPlaying: Boolean,
        val positionMs: Long,
        val lastUpdate: Long,
        val queue: List<Track>,
    )

    private fun encodeTrackInfo(track: Track): ByteArray = ProtoWriter().apply {
        writeString(1, track.id)
        writeString(2, track.title)
        writeString(3, track.artist)
        writeString(4, track.album)
        writeInt64(5, parseDurationToMs(track.duration))
        writeString(6, track.artworkUrl.orEmpty())
    }.toByteArray()

    private fun decodeTrackInfo(bytes: ByteArray): Track {
        val r = ProtoReader(bytes)
        var id = ""
        var title = ""
        var artist = ""
        var album = ""
        var durationMs = 0L
        var thumb = ""
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            val field = tag ushr 3
            val wire = tag and 7
            when (field) {
                1 -> id = r.readString()
                2 -> title = r.readString()
                3 -> artist = r.readString()
                4 -> album = r.readString()
                5 -> durationMs = r.readVarint()
                6 -> thumb = r.readString()
                else -> r.skipField(wire)
            }
        }
        return Track(
            id = id,
            title = title.ifBlank { "Synced track" },
            artist = artist.ifBlank { "Unknown artist" },
            album = album,
            duration = formatDurationMs(durationMs),
            artworkSeed = abs(id.hashCode().toLong()),
            artworkUrl = thumb.ifBlank { null },
        )
    }

    private fun decodeEnvelope(bytes: ByteArray): DecodedEnvelope {
        val r = ProtoReader(bytes)
        var type = ""
        var payload = ByteArray(0)
        var compressed = false
        var reqId = 0L
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            val field = tag ushr 3
            val wire = tag and 7
            when (field) {
                1 -> type = r.readString()
                2 -> payload = r.readBytes()
                3 -> compressed = r.readVarint() != 0L
                4 -> reqId = r.readVarint()
                else -> r.skipField(wire)
            }
        }
        return DecodedEnvelope(type, payload, compressed, reqId)
    }

    private fun decodeRoomCreated(bytes: ByteArray): DecodedRoomCreated {
        val r = ProtoReader(bytes)
        var code = ""
        var uid = ""
        var token = ""
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> code = r.readString()
                2 -> uid = r.readString()
                3 -> token = r.readString()
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedRoomCreated(code, uid, token)
    }

    private fun decodeJoinRequest(bytes: ByteArray): RoomJoinRequest {
        val (uid, uname) = decodeUserPair(bytes)
        return RoomJoinRequest(uid, uname.ifBlank { "Listener" })
    }

    private fun decodeUserInfo(bytes: ByteArray): RoomUser {
        val r = ProtoReader(bytes)
        var uid = ""
        var uname = ""
        var isHost = false
        var isConnected = true
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> uid = r.readString()
                2 -> uname = r.readString()
                3 -> isHost = r.readVarint() != 0L
                4 -> isConnected = r.readVarint() != 0L
                else -> r.skipField(tag and 7)
            }
        }
        return RoomUser(uid, uname.ifBlank { "Listener" }, isHost, isConnected)
    }

    private fun decodeRoomState(bytes: ByteArray): DecodedRoomState {
        val r = ProtoReader(bytes)
        var code = ""
        var hostId = ""
        val users = mutableListOf<RoomUser>()
        var currentTrack: Track? = null
        var isPlaying = false
        var posMs = 0L
        var lastUpdate = 0L
        val queue = mutableListOf<Track>()
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> code = r.readString()
                2 -> hostId = r.readString()
                3 -> users += decodeUserInfo(r.readBytes())
                4 -> currentTrack = decodeTrackInfo(r.readBytes())
                5 -> isPlaying = r.readVarint() != 0L
                6 -> posMs = r.readVarint()
                7 -> lastUpdate = r.readVarint()
                9 -> queue += decodeTrackInfo(r.readBytes())
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedRoomState(code, hostId, users, currentTrack, isPlaying, posMs, lastUpdate, queue)
    }

    private fun decodeJoinApproved(bytes: ByteArray): DecodedJoinApproved {
        val r = ProtoReader(bytes)
        var code = ""
        var uid = ""
        var token = ""
        var state: DecodedRoomState? = null
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> code = r.readString()
                2 -> uid = r.readString()
                3 -> token = r.readString()
                4 -> state = decodeRoomState(r.readBytes())
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedJoinApproved(code, uid, token, state)
    }

    private fun decodeReconnected(bytes: ByteArray): DecodedReconnected {
        val r = ProtoReader(bytes)
        var code = ""
        var uid = ""
        var state: DecodedRoomState? = null
        var isHost = false
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> code = r.readString()
                2 -> uid = r.readString()
                3 -> state = decodeRoomState(r.readBytes())
                4 -> isHost = r.readVarint() != 0L
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedReconnected(code, uid, state, isHost)
    }

    private fun decodePlaybackAction(bytes: ByteArray): DecodedPlaybackAction {
        val r = ProtoReader(bytes)
        var action = ""
        var trackId = ""
        var posMs = 0L
        var trackInfo: Track? = null
        val queue = mutableListOf<Track>()
        var serverTime = 0L
        var originUserId = ""
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> action = r.readString()
                2 -> trackId = r.readString()
                3 -> posMs = r.readVarint()
                4 -> trackInfo = decodeTrackInfo(r.readBytes())
                6 -> queue += decodeTrackInfo(r.readBytes())
                9 -> serverTime = r.readVarint()
                13 -> originUserId = r.readString()
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedPlaybackAction(action, trackId, posMs, trackInfo, queue, serverTime, originUserId)
    }

    private fun decodeSyncState(bytes: ByteArray): DecodedSyncState {
        val r = ProtoReader(bytes)
        var currentTrack: Track? = null
        var isPlaying = false
        var posMs = 0L
        var lastUpdate = 0L
        val queue = mutableListOf<Track>()
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> currentTrack = decodeTrackInfo(r.readBytes())
                2 -> isPlaying = r.readVarint() != 0L
                3 -> posMs = r.readVarint()
                4 -> lastUpdate = r.readVarint()
                5 -> queue += decodeTrackInfo(r.readBytes())
                else -> r.skipField(tag and 7)
            }
        }
        return DecodedSyncState(currentTrack, isPlaying, posMs, lastUpdate, queue)
    }

    private fun decodeSuggestionReceived(bytes: ByteArray): RoomSuggestion? {
        val r = ProtoReader(bytes)
        var sugId = ""
        var fromName = ""
        var track: Track? = null
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> sugId = r.readString()
                3 -> fromName = r.readString()
                4 -> track = decodeTrackInfo(r.readBytes())
                else -> r.skipField(tag and 7)
            }
        }
        val t = track ?: return null
        return RoomSuggestion(sugId, fromName.ifBlank { "Guest" }, t)
    }

    private fun decodePong(bytes: ByteArray): Triple<Long, Long, Long> {
        val r = ProtoReader(bytes)
        var c = 0L
        var sr = 0L
        var ss = 0L
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> c = r.readVarint()
                2 -> sr = r.readVarint()
                3 -> ss = r.readVarint()
                else -> r.skipField(tag and 7)
            }
        }
        return Triple(c, sr, ss)
    }

    private fun decodeUserPair(bytes: ByteArray): Pair<String, String> {
        val r = ProtoReader(bytes)
        var f1 = ""
        var f2 = ""
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            when (tag ushr 3) {
                1 -> f1 = r.readString()
                2 -> f2 = r.readString()
                else -> r.skipField(tag and 7)
            }
        }
        return f1 to f2
    }

    private fun decodeSingleString(bytes: ByteArray, fieldNumber: Int): String {
        val r = ProtoReader(bytes)
        while (r.hasMore()) {
            val tag = r.readVarint().toInt()
            if ((tag ushr 3) == fieldNumber) return r.readString()
            r.skipField(tag and 7)
        }
        return ""
    }

    private fun gzipCompress(input: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { it.write(input) }
        return bos.toByteArray()
    }

    private fun gzipDecompress(input: ByteArray): ByteArray {
        return GZIPInputStream(ByteArrayInputStream(input)).use { it.readBytes() }
    }

    private fun parseDurationToMs(duration: String): Long {
        val parts = duration.split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60L + parts[1]) * 1000L
            3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
            else -> 0L
        }
    }

    private fun formatDurationMs(ms: Long): String {
        if (ms <= 0L) return ""
        val totalSec = ms / 1000L
        val m = totalSec / 60L
        val s = totalSec % 60L
        return "$m:${s.toString().padStart(2, '0')}"
    }
}
