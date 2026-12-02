package io.github.jgfyyvzss.soarlog.ui

import io.github.jgfyyvzss.soarlog.SoarLogApp
import io.github.jgfyyvzss.soarlog.data.LogbookDatabase
import io.github.jgfyyvzss.soarlog.data.SchemaSql

/**
 * One in-memory database for every UI test in the process. The app keeps the first database it is given (its
 * services are `by lazy`), so a database closed after one test would break the next. Instead this one is never
 * closed, and each test starts from an empty, freshly seeded logbook.
 */
object UiTestDatabase {
    private var db: LogbookDatabase? = null

    fun fresh(app: SoarLogApp): LogbookDatabase {
        val d = db ?: LogbookDatabase.inMemory(app).also { db = it; SoarLogApp.testDatabase = it }
        d.clearAllTables()
        val sql = d.openHelper.writableDatabase
        SchemaSql.seed(sql::execSQL)
        return d
    }
}
