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

    // UserDao
    @Query("select * from User")
    fun getUsers(): LiveData<List<User>>

    @Query("select * from User")
    suspend fun getUsersList(): List<User>

    @Query("SELECT * FROM User WHERE user_Id = :user_id LIMIT 1")
    suspend fun getOneUser(user_id: String): User?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user:User) : Long

    @Update
    suspend fun update(user:User)

    @Delete
    suspend fun delete(user:User) : Int

    @Query("""
    SELECT u.*, COUNT(m.messageId) as messageCount 
    FROM User u 
    LEFT JOIN Message m ON u.user_Id = m.userId 
    GROUP BY u.user_Id 
    ORDER BY messageCount DESC
""")
    suspend fun getUsersWithMessageCount(): List<UserWithMessageCount>

    @Query("""
    SELECT DISTINCT u.* 
    FROM User u 
    INNER JOIN Message m ON u.user_Id = m.userId 
    WHERE m.placeId = :placeId
""")
    suspend fun getUsersByPlace(placeId: String): List<User>

    @Query("""
    SELECT u.*, COUNT(m.messageId) as messageCount 
    FROM User u 
    LEFT JOIN Message m ON u.user_Id = m.userId 
    WHERE m.placeId = :placeId
    GROUP BY u.user_Id 
    ORDER BY messageCount DESC
""")
    suspend fun getUsersWithMessageCountByPlace(placeId: String): List<UserWithMessageCount>

    @Query("SELECT * FROM user WHERE user_Id = :userId LIMIT 1")
    suspend fun getUserSync(userId: String): User?
}