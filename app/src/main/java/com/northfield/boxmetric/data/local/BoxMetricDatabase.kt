package com.northfield.boxmetric.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.boxmetric.domain.model.BoxPresetRecord
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "parcel_measurements")
data class ParcelMeasurementEntity(
    @PrimaryKey val id: String,
    val label: String,
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    val actualWeightGrams: Double,
    val bestCarrierName: String,
    val billableWeightLb: Int,
    val estimatedSavingsUsd: Double,
    val calibrationSource: String,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): ParcelMeasurementRecord = ParcelMeasurementRecord(
        id = id,
        label = label,
        lengthMm = lengthMm,
        widthMm = widthMm,
        heightMm = heightMm,
        actualWeightGrams = actualWeightGrams,
        bestCarrierName = bestCarrierName,
        billableWeightLb = billableWeightLb,
        estimatedSavingsUsd = estimatedSavingsUsd,
        calibrationSource = calibrationSource,
        createdAtEpochMs = createdAtEpochMs,
    )

    companion object {
        fun fromDomain(record: ParcelMeasurementRecord): ParcelMeasurementEntity {
            return ParcelMeasurementEntity(
                id = record.id,
                label = record.label,
                lengthMm = record.lengthMm,
                widthMm = record.widthMm,
                heightMm = record.heightMm,
                actualWeightGrams = record.actualWeightGrams,
                bestCarrierName = record.bestCarrierName,
                billableWeightLb = record.billableWeightLb,
                estimatedSavingsUsd = record.estimatedSavingsUsd,
                calibrationSource = record.calibrationSource,
                createdAtEpochMs = record.createdAtEpochMs,
            )
        }
    }
}

@Entity(tableName = "box_presets")
data class BoxPresetEntity(
    @PrimaryKey val id: String,
    val skuCode: String,
    val name: String,
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    val tareWeightGrams: Double,
    val unitCostUsd: Double,
) {
    fun toDomain(): BoxPresetRecord = BoxPresetRecord(
        id = id,
        skuCode = skuCode,
        name = name,
        lengthMm = lengthMm,
        widthMm = widthMm,
        heightMm = heightMm,
        tareWeightGrams = tareWeightGrams,
        unitCostUsd = unitCostUsd,
    )

    companion object {
        fun fromDomain(record: BoxPresetRecord): BoxPresetEntity = BoxPresetEntity(
            id = record.id,
            skuCode = record.skuCode,
            name = record.name,
            lengthMm = record.lengthMm,
            widthMm = record.widthMm,
            heightMm = record.heightMm,
            tareWeightGrams = record.tareWeightGrams,
            unitCostUsd = record.unitCostUsd,
        )
    }
}

@Entity(tableName = "custom_carriers")
data class CustomCarrierEntity(
    @PrimaryKey val id: String,
    val name: String,
    val divisorImperial: Double,
    val divisorMetric: Double,
    val maxLengthPlusGirthIn: Double,
    val oversizeThresholdIn: Double,
    val baseRatePerLbUsd: Double,
    val oversizeSurchargeUsd: Double,
) {
    fun toDomain(): CarrierDivisorProfile = CarrierDivisorProfile(
        id = id,
        name = name,
        divisorImperial = divisorImperial,
        divisorMetric = divisorMetric,
        maxLengthPlusGirthIn = maxLengthPlusGirthIn,
        oversizeThresholdIn = oversizeThresholdIn,
        baseRatePerLbUsd = baseRatePerLbUsd,
        oversizeSurchargeUsd = oversizeSurchargeUsd,
        isCustom = true,
    )

    companion object {
        fun fromDomain(profile: CarrierDivisorProfile): CustomCarrierEntity = CustomCarrierEntity(
            id = profile.id,
            name = profile.name,
            divisorImperial = profile.divisorImperial,
            divisorMetric = profile.divisorMetric,
            maxLengthPlusGirthIn = profile.maxLengthPlusGirthIn,
            oversizeThresholdIn = profile.oversizeThresholdIn,
            baseRatePerLbUsd = profile.baseRatePerLbUsd,
            oversizeSurchargeUsd = profile.oversizeSurchargeUsd,
        )
    }
}

@Dao
interface ParcelMeasurementDao {
    @Query("SELECT * FROM parcel_measurements ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<ParcelMeasurementEntity>>

    @Query("SELECT * FROM parcel_measurements ORDER BY createdAtEpochMs DESC")
    suspend fun getAllOnce(): List<ParcelMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ParcelMeasurementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ParcelMeasurementEntity>)

    @Query("DELETE FROM parcel_measurements WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BoxPresetDao {
    @Query("SELECT * FROM box_presets ORDER BY skuCode ASC")
    fun observeAll(): Flow<List<BoxPresetEntity>>

    @Query("SELECT * FROM box_presets ORDER BY skuCode ASC")
    suspend fun getAllOnce(): List<BoxPresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BoxPresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BoxPresetEntity>)

    @Query("DELETE FROM box_presets WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomCarrierDao {
    @Query("SELECT * FROM custom_carriers ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomCarrierEntity>>

    @Query("SELECT * FROM custom_carriers ORDER BY name ASC")
    suspend fun getAllOnce(): List<CustomCarrierEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomCarrierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CustomCarrierEntity>)

    @Query("DELETE FROM custom_carriers WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        ParcelMeasurementEntity::class,
        BoxPresetEntity::class,
        CustomCarrierEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BoxMetricDatabase : RoomDatabase() {
    abstract fun measurementDao(): ParcelMeasurementDao
    abstract fun boxPresetDao(): BoxPresetDao
    abstract fun customCarrierDao(): CustomCarrierDao

    companion object {
        @Volatile
        private var instance: BoxMetricDatabase? = null

        fun getInstance(context: Context): BoxMetricDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoxMetricDatabase::class.java,
                    "boxmetric.db",
                ).build().also { instance = it }
            }
        }
    }
}
