package pt.ipp.estg.chatgrupo5.databasa.data

import androidx.room.*

@Dao
interface DirectMessageDao {

    // Busca conversa entre 2 users
    @Query("""
        SELECT * FROM DirectMessage 
        WHERE (senderId = :userId1 AND receiverId = :userId2) 
           OR (senderId = :userId2 AND receiverId = :userId1)
        ORDER BY date ASC
    """)
    suspend fun getConversation(userId1: String, userId2: String): List<DirectMessage>

    // Lista de conversas (última mensagem de cada contato)
    @Query("""
        SELECT * FROM DirectMessage 
        WHERE senderId = :currentUserId OR receiverId = :currentUserId
        GROUP BY CASE 
            WHEN senderId = :currentUserId THEN receiverId 
            ELSE senderId 
        END
        ORDER BY date DESC
    """)
    suspend fun getConversationList(currentUserId: String): List<DirectMessage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: DirectMessage): Long

    @Update
    suspend fun updateMessage(message: DirectMessage)

    @Delete
    suspend fun deleteMessage(message: DirectMessage): Int
}