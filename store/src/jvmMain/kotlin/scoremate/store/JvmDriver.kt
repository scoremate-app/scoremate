package scoremate.store

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import scoremate.store.db.ScoreMateDatabase
import java.util.Properties

/** An in-memory database with the current schema, for tests on the JVM. */
fun inMemoryDriver(): SqlDriver =
    JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties().apply { put("foreign_keys", "true") })
        .also { ScoreMateDatabase.Schema.create(it) }
