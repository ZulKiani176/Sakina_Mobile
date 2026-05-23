package com.sakina.app.data.tasbeeh

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface TasbeehRepository {
    fun observeSessions(uid: String): Flow<Response<List<TasbeehSession>>>

    suspend fun saveSession(uid: String, session: TasbeehSession): Response<TasbeehSession>

    suspend fun deleteSession(uid: String, sessionId: String): Response<Unit>
}