package pt.ipp.estg.chatgrupo5.database


import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface MessageDao {
    // Lista todas as mensagens
    @Query("SELECT * FROM Message ORDER BY date ASC")
    suspend fun getAllMessages(): List<Message>

    // Lista mensagens por lugar
    @Query("SELECT * FROM Message WHERE placeId = :placeId ORDER BY date ASC")
    fun getMessagesByPlace(placeId: String): LiveData<List<Message>>

    // Lista mensagens por lugar com email do utilizador
    @Query("""
        SELECT m.messageId, m.placeId, m.userId, m.text, m.date, 
               COALESCE(u.email, m.userId) as userEmail 
        FROM Message m 
        LEFT JOIN User u ON m.userId = u.user_Id 
        WHERE m.placeId = :placeId 
        ORDER BY m.date ASC
    """)
    fun getMessagesByPlaceWithUserEmail(placeId: String): LiveData<List<MessageWithUserEmail>>

    // Lista mensagens por utilizador
    @Query("SELECT * FROM Message WHERE userId = :userId ORDER BY date ASC")
    suspend fun getMessagesByUser(userId: String): List<Message>

    // Lista uma mensagem específica (por ID)
    @Query("SELECT * FROM Message WHERE messageId = :id LIMIT 1")
    suspend fun getMessageById(id: Int): Message?

    // Inserir mensagem (ou várias)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<Message>): List<Long>

    // Atualizar mensagem
    @Update
    suspend fun updateMessage(message: Message)

    // Apagar mensagem
    @Delete
    suspend fun deleteMessage(message: Message): Int

    // Apagar todas as mensagens de um lugar (útil ao apagar Place)
    @Query("DELETE FROM Message WHERE placeId = :placeId")
    suspend fun deleteMessagesByPlace(placeId: String): Int
}