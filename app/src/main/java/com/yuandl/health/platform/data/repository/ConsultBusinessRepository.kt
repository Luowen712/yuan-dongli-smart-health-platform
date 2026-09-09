package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.ConsultMessage
import com.yuandl.health.platform.data.model.ConsultSession
import com.yuandl.health.platform.data.model.ConsultStatus
import com.yuandl.health.platform.data.model.MessageType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 在线咨询本地 mock 仓库：会话列表、会话消息历史、收发消息、关闭会话。
 */
object ConsultBusinessRepository {

    private val _sessions = MutableStateFlow<List<ConsultSession>>(emptyList())
    val sessions: StateFlow<List<ConsultSession>> = _sessions.asStateFlow()

    private val _messages = MutableStateFlow<List<ConsultMessage>>(emptyList())
    val messages: StateFlow<List<ConsultMessage>> = _messages.asStateFlow()

    private val timestampFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun createSession(therapistId: String, therapistName: String, symptom: String): ConsultSession {
        val session = ConsultSession(
            id = "cs-${System.currentTimeMillis()}",
            therapistId = therapistId,
            therapistName = therapistName,
            symptom = symptom,
            status = ConsultStatus.ACTIVE,
            createdAt = now()
        )
        _sessions.value = listOf(session) + _sessions.value
        return session
    }

    fun getSession(sessionId: String): ConsultSession? =
        _sessions.value.find { it.id == sessionId }

    fun getMessages(sessionId: String): List<ConsultMessage> =
        _messages.value.filter { it.sessionId == sessionId }

    fun sendMessage(sessionId: String, senderId: String, senderName: String, content: String): ConsultMessage {
        val message = ConsultMessage(
            id = "cm-${System.currentTimeMillis()}",
            sessionId = sessionId,
            senderId = senderId,
            senderName = senderName,
            content = content,
            messageType = MessageType.TEXT,
            timestamp = now()
        )
        _messages.value = _messages.value + message
        return message
    }

    fun closeSession(sessionId: String) {
        _sessions.value = _sessions.value.map {
            if (it.id == sessionId) it.copy(status = ConsultStatus.CLOSED) else it
        }
    }

    private fun now(): String = LocalDateTime.now().format(timestampFormat)
}
