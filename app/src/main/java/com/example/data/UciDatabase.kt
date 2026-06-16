package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Entities
@Entity(tableName = "recent_searches")
data class RecentSearch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_programs")
data class FavoriteProgram(
    @PrimaryKey val programId: String,
    val timestamp: Long = System.currentTimeMillis()
)

// 2. DAOs
@Dao
interface SearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestamp DESC LIMIT 10")
    fun getRecentSearches(): Flow<List<RecentSearch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: RecentSearch)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteSearchByQuery(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearAll()
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_programs ORDER BY timestamp DESC")
    fun getFavoritePrograms(): Flow<List<FavoriteProgram>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteProgram)

    @Query("DELETE FROM favorite_programs WHERE programId = :programId")
    suspend fun deleteFavorite(programId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_programs WHERE programId = :programId)")
    fun isFavorite(programId: String): Flow<Boolean>
}

// 3. Database
@Database(
    entities = [RecentSearch::class, FavoriteProgram::class],
    version = 1,
    exportSchema = false
)
abstract class UciDatabase : RoomDatabase() {
    abstract fun searchDao(): SearchDao
    abstract fun favoriteDao(): FavoriteDao
}
