package pt.ipp.estg.chatgrupo5.databasa.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {

    @Query("select * from User")
    suspend fun getUsers(): List<User>

    @Query("SELECT * FROM User WHERE user_Id = :user_id LIMIT 1")
    suspend fun getOneUser(user_id: String): User?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user:User) : Long

    @Update
    suspend fun update(user:User)

    @Delete
    suspend fun delete(user:User) : Int
}