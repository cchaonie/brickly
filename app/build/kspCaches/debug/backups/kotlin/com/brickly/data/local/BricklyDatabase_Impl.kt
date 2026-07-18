package com.brickly.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.brickly.`data`.local.dao.CycleDao
import com.brickly.`data`.local.dao.CycleDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BricklyDatabase_Impl : BricklyDatabase() {
  private val _cycleDao: Lazy<CycleDao> = lazy {
    CycleDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "5130fcd75f5646da1d2d9259b3c3e093", "94a0b9d4ac12411968085561d64a3883") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cycles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitName` TEXT NOT NULL, `modelSlug` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `dayCount` INTEGER NOT NULL, `status` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `completed_dates` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cycleId` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, FOREIGN KEY(`cycleId`) REFERENCES `cycles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_completed_dates_cycleId` ON `completed_dates` (`cycleId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5130fcd75f5646da1d2d9259b3c3e093')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `cycles`")
        connection.execSQL("DROP TABLE IF EXISTS `completed_dates`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsCycles: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCycles.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCycles.put("habitName", TableInfo.Column("habitName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCycles.put("modelSlug", TableInfo.Column("modelSlug", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCycles.put("startedAt", TableInfo.Column("startedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCycles.put("dayCount", TableInfo.Column("dayCount", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCycles.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCycles: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCycles: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCycles: TableInfo = TableInfo("cycles", _columnsCycles, _foreignKeysCycles,
            _indicesCycles)
        val _existingCycles: TableInfo = read(connection, "cycles")
        if (!_infoCycles.equals(_existingCycles)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cycles(com.brickly.data.local.entity.CycleEntity).
              | Expected:
              |""".trimMargin() + _infoCycles + """
              |
              | Found:
              |""".trimMargin() + _existingCycles)
        }
        val _columnsCompletedDates: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCompletedDates.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletedDates.put("cycleId", TableInfo.Column("cycleId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletedDates.put("completedAt", TableInfo.Column("completedAt", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCompletedDates: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysCompletedDates.add(TableInfo.ForeignKey("cycles", "CASCADE", "NO ACTION",
            listOf("cycleId"), listOf("id")))
        val _indicesCompletedDates: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCompletedDates.add(TableInfo.Index("index_completed_dates_cycleId", false,
            listOf("cycleId"), listOf("ASC")))
        val _infoCompletedDates: TableInfo = TableInfo("completed_dates", _columnsCompletedDates,
            _foreignKeysCompletedDates, _indicesCompletedDates)
        val _existingCompletedDates: TableInfo = read(connection, "completed_dates")
        if (!_infoCompletedDates.equals(_existingCompletedDates)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |completed_dates(com.brickly.data.local.entity.CompletedDateEntity).
              | Expected:
              |""".trimMargin() + _infoCompletedDates + """
              |
              | Found:
              |""".trimMargin() + _existingCompletedDates)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "cycles", "completed_dates")
  }

  public override fun clearAllTables() {
    super.performClear(true, "cycles", "completed_dates")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(CycleDao::class, CycleDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun cycleDao(): CycleDao = _cycleDao.value
}
