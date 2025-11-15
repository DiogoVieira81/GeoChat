package pt.ipp.estg.chatgrupo5.databasa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [Place::class, User::class, Message::class, DirectMessage::class], //adicionamos as 4 entidades
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // DAOs
    abstract fun getPlaceDao(): PlaceDao
    abstract fun getUserDao(): UserDao
    abstract fun getMessageDao(): MessageDao
    abstract fun getDirectMessageDao(): DirectMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app-database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true) // apaga e recria a BD se houver mudanças no schema
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
