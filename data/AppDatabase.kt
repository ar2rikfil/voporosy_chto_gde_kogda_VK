package ru.example.cards.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "cards",
    indices = [Index(value = ["sourceKey"], unique = true)]
)
data class Card(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val question: String,
    val answer: String,
    val lastResult: Boolean? = null,
    val reviewCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val sourceKey: String? = null
)

@Dao
interface CardDao {
    @Query("SELECT * FROM cards ORDER BY id DESC")
    fun observeAll(): Flow<List<Card>>

    @Query("SELECT * FROM cards ORDER BY id DESC")
    suspend fun getAll(): List<Card>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(cards: List<Card>): List<Long>

    @Query("DELETE FROM cards WHERE id = :id")
    suspend fun delete(id: Long)

    @Query(
        """
        UPDATE cards
        SET lastResult = :known,
            reviewCount = reviewCount + 1,
            updatedAt = :now
        WHERE id = :id
        """
    )
    suspend fun review(id: Long, known: Boolean, now: Long): Int

    @Query(
        """
        UPDATE cards
        SET lastResult = NULL, reviewCount = 0, updatedAt = :now
        """
    )
    suspend fun resetProgress(now: Long)
}

@Database(
    entities = [Card::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
}
