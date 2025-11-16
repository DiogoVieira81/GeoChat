package pt.ipp.estg.chatgrupo5.databasa.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PlaceDao {

    @Query("select * from Place")
    fun getPlaces(): LiveData<List<Place>>

    @Query("select * from Place")
    suspend fun getPlacesList(): List<Place>

    @Query("SELECT * FROM Place WHERE place_Id = :place_id LIMIT 1")
    suspend fun getOnePlace(place_id: String): Place?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(place: Place): Long

    @Update
    suspend fun update(place: Place)

    @Delete
    suspend fun delete(place: Place): Int

    @Query("SELECT DISTINCT categoria FROM Place ORDER BY categoria ASC")
    fun getDistinctCategories(): LiveData<List<String>>

    @Query("SELECT DISTINCT categoria FROM Place ORDER BY categoria ASC")
    suspend fun getDistinctCategoriesList(): List<String>
}