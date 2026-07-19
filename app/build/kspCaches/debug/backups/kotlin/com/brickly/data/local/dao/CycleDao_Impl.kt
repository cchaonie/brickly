package com.brickly.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.brickly.`data`.local.Converters
import com.brickly.`data`.local.entity.CompletedDateEntity
import com.brickly.`data`.local.entity.CycleEntity
import com.brickly.`data`.local.entity.CycleStatus
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CycleDao_Impl(
  __db: RoomDatabase,
) : CycleDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCycleEntity: EntityInsertAdapter<CycleEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfCompletedDateEntity: EntityInsertAdapter<CompletedDateEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCycleEntity = object : EntityInsertAdapter<CycleEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `cycles` (`id`,`habitName`,`modelSlug`,`startedAt`,`dayCount`,`status`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CycleEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.habitName)
        statement.bindText(3, entity.modelSlug)
        statement.bindLong(4, entity.startedAt)
        statement.bindLong(5, entity.dayCount.toLong())
        val _tmp: String = __converters.fromCycleStatus(entity.status)
        statement.bindText(6, _tmp)
      }
    }
    this.__insertAdapterOfCompletedDateEntity = object : EntityInsertAdapter<CompletedDateEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `completed_dates` (`id`,`cycleId`,`completedAt`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CompletedDateEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.cycleId)
        statement.bindLong(3, entity.completedAt)
      }
    }
  }

  public override suspend fun insertCycle(cycle: CycleEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfCycleEntity.insertAndReturnId(_connection, cycle)
    _result
  }

  public override suspend fun insertCompletedDate(date: CompletedDateEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCompletedDateEntity.insertAndReturnId(_connection, date)
    _result
  }

  public override fun observeActiveCycle(status: String): Flow<CycleEntity?> {
    val _sql: String = "SELECT * FROM cycles WHERE status = ? ORDER BY startedAt DESC LIMIT 1"
    return createFlow(__db, false, arrayOf("cycles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitName: Int = getColumnIndexOrThrow(_stmt, "habitName")
        val _columnIndexOfModelSlug: Int = getColumnIndexOrThrow(_stmt, "modelSlug")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfDayCount: Int = getColumnIndexOrThrow(_stmt, "dayCount")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: CycleEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitName: String
          _tmpHabitName = _stmt.getText(_columnIndexOfHabitName)
          val _tmpModelSlug: String
          _tmpModelSlug = _stmt.getText(_columnIndexOfModelSlug)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpDayCount: Int
          _tmpDayCount = _stmt.getLong(_columnIndexOfDayCount).toInt()
          val _tmpStatus: CycleStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toCycleStatus(_tmp)
          _result =
              CycleEntity(_tmpId,_tmpHabitName,_tmpModelSlug,_tmpStartedAt,_tmpDayCount,_tmpStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getActiveCycle(status: String): CycleEntity? {
    val _sql: String = "SELECT * FROM cycles WHERE status = ? ORDER BY startedAt DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitName: Int = getColumnIndexOrThrow(_stmt, "habitName")
        val _columnIndexOfModelSlug: Int = getColumnIndexOrThrow(_stmt, "modelSlug")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfDayCount: Int = getColumnIndexOrThrow(_stmt, "dayCount")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: CycleEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitName: String
          _tmpHabitName = _stmt.getText(_columnIndexOfHabitName)
          val _tmpModelSlug: String
          _tmpModelSlug = _stmt.getText(_columnIndexOfModelSlug)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpDayCount: Int
          _tmpDayCount = _stmt.getLong(_columnIndexOfDayCount).toInt()
          val _tmpStatus: CycleStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toCycleStatus(_tmp)
          _result =
              CycleEntity(_tmpId,_tmpHabitName,_tmpModelSlug,_tmpStartedAt,_tmpDayCount,_tmpStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllCycles(): Flow<List<CycleEntity>> {
    val _sql: String = "SELECT * FROM cycles ORDER BY startedAt DESC"
    return createFlow(__db, false, arrayOf("cycles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitName: Int = getColumnIndexOrThrow(_stmt, "habitName")
        val _columnIndexOfModelSlug: Int = getColumnIndexOrThrow(_stmt, "modelSlug")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfDayCount: Int = getColumnIndexOrThrow(_stmt, "dayCount")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<CycleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CycleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitName: String
          _tmpHabitName = _stmt.getText(_columnIndexOfHabitName)
          val _tmpModelSlug: String
          _tmpModelSlug = _stmt.getText(_columnIndexOfModelSlug)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpDayCount: Int
          _tmpDayCount = _stmt.getLong(_columnIndexOfDayCount).toInt()
          val _tmpStatus: CycleStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toCycleStatus(_tmp)
          _item =
              CycleEntity(_tmpId,_tmpHabitName,_tmpModelSlug,_tmpStartedAt,_tmpDayCount,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCompletedDates(cycleId: Long): List<CompletedDateEntity> {
    val _sql: String = "SELECT * FROM completed_dates WHERE cycleId = ? ORDER BY completedAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cycleId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCycleId: Int = getColumnIndexOrThrow(_stmt, "cycleId")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<CompletedDateEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletedDateEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCycleId: Long
          _tmpCycleId = _stmt.getLong(_columnIndexOfCycleId)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item = CompletedDateEntity(_tmpId,_tmpCycleId,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCompletedDates(cycleId: Long): Flow<List<CompletedDateEntity>> {
    val _sql: String = "SELECT * FROM completed_dates WHERE cycleId = ? ORDER BY completedAt ASC"
    return createFlow(__db, false, arrayOf("completed_dates")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cycleId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCycleId: Int = getColumnIndexOrThrow(_stmt, "cycleId")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<CompletedDateEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletedDateEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCycleId: Long
          _tmpCycleId = _stmt.getLong(_columnIndexOfCycleId)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item = CompletedDateEntity(_tmpId,_tmpCycleId,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCompletedCount(cycleId: Long): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM completed_dates WHERE cycleId = ?"
    return createFlow(__db, false, arrayOf("completed_dates")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cycleId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateCycleStatus(cycleId: Long, status: String) {
    val _sql: String = "UPDATE cycles SET status = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindLong(_argIndex, cycleId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun failActiveCycles() {
    val _sql: String = "UPDATE cycles SET status = 'FAILED' WHERE status = 'ACTIVE'"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllCycles() {
    val _sql: String = "DELETE FROM cycles"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllCompletedDates() {
    val _sql: String = "DELETE FROM completed_dates"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
