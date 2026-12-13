package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class SendaTypeConverters {
    @TypeConverter
    fun fromIndicatorType(value: IndicatorType): String = value.name

    @TypeConverter
    fun toIndicatorType(value: String): IndicatorType = IndicatorType.valueOf(value)

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)

    @TypeConverter
    fun fromEthicsFramework(value: EthicsFramework): String = value.name

    @TypeConverter
    fun toEthicsFramework(value: String): EthicsFramework = EthicsFramework.valueOf(value)

    @TypeConverter
    fun fromFinancialState(value: FinancialState): String = value.name

    @TypeConverter
    fun toFinancialState(value: String): FinancialState = FinancialState.valueOf(value)
}

@Database(
    entities = [
        OrganizationEntity::class,
        ProjectEntity::class,
        PolicyVersionEntity::class,
        LogicalNodeEntity::class,
        IndicatorEntity::class,
        MeasurementEntity::class,
        AlertEntity::class,
        DynamicFormFieldEntity::class,
        FieldRecordEntity::class,
        ConsentEntity::class,
        AppealEntity::class,
        DocumentEvidenceEntity::class,
        GrantEntity::class,
        BudgetAllocationEntity::class,
        ExpenseEntity::class,
        SyncOutboxEntity::class,
        SecurityControlEntity::class,
        AuditLogEntity::class,
        AtlasWorkspaceEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(SendaTypeConverters::class)
abstract class SendaDatabase : RoomDatabase() {
    abstract fun sendaDao(): SendaDao

    companion object {
        @Volatile
        private var INSTANCE: SendaDatabase? = null

        fun getInstance(context: Context): SendaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SendaDatabase::class.java,
                    "senda_me_offline_ssot.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
