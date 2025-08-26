package com.theflyy.leapaidairy.data


import kotlinx.coroutines.flow.Flow

class ChatRepository(private val dao: MessageDao) {
    fun messages(): Flow<List<MessageEntity>> = dao.observeAll()
    suspend fun add(role: String, content: String, time: Long = System.currentTimeMillis()) {
        dao.insert(MessageEntity(role = role, content = content, timestamp = time))
    }
    suspend fun clear() = dao.clearAll()
}
