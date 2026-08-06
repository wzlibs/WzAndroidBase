package com.wz.base.core.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * App Room database. Bump [VERSION] and provide a migration in `MIGRATIONS` for every schema
 * change. New entities/DAOs are listed in [entities].
 */
@Database(
    entities = [UserProfileEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val VERSION = 1

        /**
         * Migration list: `MIGRATION_1_2`, `MIGRATION_2_3`, ... appended here as the schema evolves.
         */
        val MIGRATIONS: Array<androidx.room.migration.Migration> = arrayOf()
    }
}
