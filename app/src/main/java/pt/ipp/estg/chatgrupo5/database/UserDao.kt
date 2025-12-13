package pt.ipp.estg.chatgrupo5.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {
    // Obter todos os utilizadores
    @Query("SELECT * FROM User")
    fun getUsers(): LiveData<List<User>>

    // Obter utilizador por ID
    @Query("SELECT * FROM User WHERE user_Id = :userId LIMIT 1")
    suspend fun getOneUser(userId: String): User?

    // Obter utilizador por ID (sincrono)
    @Query("SELECT * FROM User WHERE user_Id = :userId LIMIT 1")
    suspend fun getUserSync(userId: String): User?

    // Obter utilizador por email
    @Query("SELECT * FROM User WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // Inserir um utilizador
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User): Long

    // Inserir vários utilizadores
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    // Atualizar utilizador
    @Update
    suspend fun update(user: User)

    // Apagar utilizador
    @Delete
    suspend fun delete(user: User): Int

    // Apagar todos os utilizadores
    @Query("DELETE FROM User")
    suspend fun deleteAllUsers()

    // Obter utilizadores com contagem de mensagens
    @Query("""
        SELECT u.user_Id as userId, u.name, COUNT(dm.messageId) as messageCount
        FROM User u
        LEFT JOIN DirectMessage dm ON u.user_Id = dm.senderId OR u.user_Id = dm.receiverId
        WHERE u.user_Id != :currentUserId
        GROUP BY u.user_Id, u.name
        ORDER BY messageCount DESC, u.name ASC
    """)
    fun getUsersWithMessageCount(currentUserId: String): LiveData<List<UserWithMessageCount>>
}