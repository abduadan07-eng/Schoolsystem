package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.example.data.model.SyncState
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "school_records",
    primaryKeys = ["schoolId", "collectionName", "docId"]
)
data class LocalRecordEntity(
    val collectionName: String,
    val docId: String,
    val schoolId: String,
    val jsonPayload: String,
    val syncState: String = SyncState.SYNCED.name,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LocalRecordDao {
    @Query(
        "SELECT * FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName " +
            "AND syncState != 'PENDING_DELETE' " +
            "ORDER BY updatedAt DESC"
    )
    fun observeCollection(schoolId: String, collectionName: String): Flow<List<LocalRecordEntity>>

    @Query(
        "SELECT * FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName " +
            "AND syncState != 'PENDING_DELETE'"
    )
    suspend fun getCollectionOnce(schoolId: String, collectionName: String): List<LocalRecordEntity>

    @Query(
        "SELECT * FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName AND docId = :docId " +
            "AND syncState != 'PENDING_DELETE' LIMIT 1"
    )
    suspend fun getRecordOnce(
        schoolId: String,
        collectionName: String,
        docId: String
    ): LocalRecordEntity?

    @Query(
        "SELECT * FROM school_records " +
            "WHERE schoolId = :schoolId AND syncState != 'SYNCED' " +
            "ORDER BY updatedAt ASC"
    )
    suspend fun getPendingRecords(schoolId: String): List<LocalRecordEntity>

    @Query(
        "SELECT COUNT(*) FROM school_records " +
            "WHERE schoolId = :schoolId AND syncState != 'SYNCED'"
    )
    fun observePendingCount(schoolId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: LocalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecords(records: List<LocalRecordEntity>)

    @Query(
        "UPDATE school_records SET syncState = 'SYNCED' " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName AND docId = :docId"
    )
    suspend fun markSynced(schoolId: String, collectionName: String, docId: String)

    @Query(
        "DELETE FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName AND docId = :docId"
    )
    suspend fun hardDelete(schoolId: String, collectionName: String, docId: String)

    @Query(
        "SELECT docId FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName " +
            "AND syncState IN ('PENDING_UPSERT', 'PENDING_DELETE')"
    )
    suspend fun getPendingDocIds(schoolId: String, collectionName: String): List<String>

    @Query(
        "DELETE FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName " +
            "AND syncState = 'SYNCED' AND docId NOT IN (:remoteDocIds)"
    )
    suspend fun deleteStaleSyncedRecords(
        schoolId: String,
        collectionName: String,
        remoteDocIds: List<String>
    )

    @Query(
        "DELETE FROM school_records " +
            "WHERE schoolId = :schoolId AND collectionName = :collectionName AND syncState = 'SYNCED'"
    )
    suspend fun deleteAllSyncedInCollection(schoolId: String, collectionName: String)

    @Transaction
    suspend fun replaceSyncedCollectionForSchool(
        schoolId: String,
        collectionName: String,
        remoteRecords: List<LocalRecordEntity>
    ) {
        val pendingIds = getPendingDocIds(schoolId, collectionName).toSet()
        val safeRemote = remoteRecords.filter { it.docId !in pendingIds }
        if (safeRemote.isNotEmpty()) {
            upsertRecords(safeRemote)
        }
        val remoteIds = remoteRecords.map { it.docId }
        if (remoteIds.isEmpty()) {
            deleteAllSyncedInCollection(schoolId, collectionName)
        } else {
            deleteStaleSyncedRecords(schoolId, collectionName, remoteIds)
        }
    }
}

@Database(
    entities = [LocalRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SchoolLocalDatabase : RoomDatabase() {
    abstract fun localRecordDao(): LocalRecordDao

    companion object {
        @Volatile
        private var instances: MutableMap<String, SchoolLocalDatabase> = mutableMapOf()

        fun getInstance(context: Context, schoolId: String): SchoolLocalDatabase {
            val safeSchoolId = schoolId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            return instances[safeSchoolId] ?: synchronized(this) {
                instances[safeSchoolId] ?: Room.databaseBuilder(
                    context.applicationContext,
                    SchoolLocalDatabase::class.java,
                    "amal_saas_${safeSchoolId}.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instances[safeSchoolId] = it }
            }
        }
    }
}
