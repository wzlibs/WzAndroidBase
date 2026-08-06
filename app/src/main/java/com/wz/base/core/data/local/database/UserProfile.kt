package com.wz.base.core.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Example entity demonstrating the local caching pattern: a cached copy of the user profile.
 */
@androidx.room.Entity(tableName = "user_profile")
data class UserProfileEntity(
    @androidx.room.PrimaryKey val id: String,
    val name: String,
    val email: String,
    val updatedAtMillis: Long,
)

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = :id")
    fun observeById(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = :id")
    suspend fun getById(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile WHERE id = :id")
    suspend fun deleteById(id: String)
}
